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

/** While the agents work on a candidacy, its screens ask again at this pace and stop once it ends. */
export const LIVE_REFRESH_MS = 1500;

const running = (candidate: { status: string }) =>
  candidate.status === 'EM_ANDAMENTO';

export const useCandidates = (openingId: number) =>
  useQuery({
    queryKey: candidateKeys.byOpening(openingId),
    queryFn: () =>
      api.get(`/openings/${openingId}/candidates`, z.array(CandidateSummary)),
    refetchInterval: (query) =>
      query.state.data?.some(running) ? LIVE_REFRESH_MS : false,
  });

export const useCandidate = (id: number) =>
  useQuery({
    queryKey: candidateKeys.detail(id),
    queryFn: () => api.get(`/candidates/${id}`, CandidateDetail),
    refetchInterval: (query) =>
      query.state.data && running(query.state.data) ? LIVE_REFRESH_MS : false,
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
