import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { z } from 'zod';
import { api } from '@/lib/api-client';
import {
  OpeningDetail,
  type OpeningInput,
  OpeningSummary,
} from '@/lib/api-types';

export const openingKeys = {
  all: ['openings'] as const,
  detail: (id: number) => ['openings', id] as const,
};

export const useOpenings = () =>
  useQuery({
    queryKey: openingKeys.all,
    queryFn: () => api.get('/openings', z.array(OpeningSummary)),
  });

export const useOpening = (id: number) =>
  useQuery({
    queryKey: openingKeys.detail(id),
    queryFn: () => api.get(`/openings/${id}`, OpeningDetail),
  });

/** After any change, the detail is fresh from the response and the list refetches. */
function useSyncOpening() {
  const queryClient = useQueryClient();
  return (opening: OpeningDetail) => {
    queryClient.setQueryData(openingKeys.detail(opening.id), opening);
    void queryClient.invalidateQueries({
      queryKey: openingKeys.all,
      exact: true,
    });
  };
}

export function useCreateOpening() {
  const sync = useSyncOpening();
  return useMutation({
    mutationFn: (input: OpeningInput) =>
      api.post('/openings', input, OpeningDetail),
    onSuccess: sync,
  });
}

export function useUpdateOpening(id: number) {
  const sync = useSyncOpening();
  return useMutation({
    mutationFn: (input: OpeningInput) =>
      api.put(`/openings/${id}`, input, OpeningDetail),
    onSuccess: sync,
  });
}

export function useSetOpeningStatus(id: number) {
  const sync = useSyncOpening();
  return useMutation({
    mutationFn: (open: boolean) =>
      api.patch(`/openings/${id}/status`, { open }, OpeningDetail),
    onSuccess: sync,
  });
}

export function useDeleteOpening(id: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => api.del(`/openings/${id}`),
    onSuccess: () => {
      queryClient.removeQueries({ queryKey: openingKeys.detail(id) });
      void queryClient.invalidateQueries({
        queryKey: openingKeys.all,
        exact: true,
      });
    },
  });
}
