import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { z } from 'zod';
import { api } from '@/lib/api-client';
import { CandidateDetail, CandidateSummary } from '@/lib/api-types';
import { openingKeys } from '../openings/queries';

export const candidateKeys = {
  all: ['candidates'] as const,
  byOpening: (openingId: number) =>
    ['openings', openingId, 'candidates'] as const,
  detail: (id: number) => ['candidates', id] as const,
};

export const useCandidates = (openingId: number) =>
  useQuery({
    queryKey: candidateKeys.byOpening(openingId),
    queryFn: () =>
      api.get(`/openings/${openingId}/candidates`, z.array(CandidateSummary)),
  });

export const useCandidate = (id: number) =>
  useQuery({
    queryKey: candidateKeys.detail(id),
    queryFn: () => api.get(`/candidates/${id}`, CandidateDetail),
  });

export interface ApplyInput {
  name: string;
  email: string;
  file: File;
  onProgress?: (fraction: number) => void;
}

/** Sends name, email and PDF; the API answers 202 and the agents take it from there. */
export function useApply(openingId: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ name, email, file, onProgress }: ApplyInput) => {
      const form = new FormData();
      form.append('name', name);
      form.append('email', email);
      form.append('file', file);
      return api.upload(
        `/openings/${openingId}/candidates`,
        form,
        CandidateSummary,
        onProgress,
      );
    },
    onSuccess: (candidate) => {
      queryClient.setQueryData<CandidateSummary[]>(
        candidateKeys.byOpening(openingId),
        (current) =>
          current
            ? [candidate, ...current.filter((c) => c.id !== candidate.id)]
            : current,
      );
      void queryClient.invalidateQueries({
        queryKey: openingKeys.detail(openingId),
        exact: true,
      });
      void queryClient.invalidateQueries({
        queryKey: openingKeys.all,
        exact: true,
      });
    },
  });
}
