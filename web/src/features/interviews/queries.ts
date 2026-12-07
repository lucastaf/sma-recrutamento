import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { z } from 'zod';
import { api } from '@/lib/api-client';
import { Interview } from '@/lib/api-types';
import { candidateKeys } from '../candidates/queries';

export const interviewKeys = { all: ['interviews'] as const };

export const useInterviews = () =>
  useQuery({
    queryKey: interviewKeys.all,
    queryFn: () => api.get('/interviews', z.array(Interview)),
  });

/** Flips "realizada" right away and rolls back if the API refuses. */
export function useSetInterviewDone() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, done }: { id: number; done: boolean }) =>
      api.patch(`/interviews/${id}`, { done }, Interview),
    onMutate: async ({ id, done }) => {
      await queryClient.cancelQueries({ queryKey: interviewKeys.all });
      const previous = queryClient.getQueryData<Interview[]>(interviewKeys.all);
      queryClient.setQueryData<Interview[]>(interviewKeys.all, (current) =>
        current?.map((item) => (item.id === id ? { ...item, done } : item)),
      );
      return { previous };
    },
    onError: (_error, _vars, context) => {
      if (context?.previous)
        queryClient.setQueryData(interviewKeys.all, context.previous);
    },
    onSuccess: (updated) => {
      queryClient.setQueryData<Interview[]>(interviewKeys.all, (current) =>
        current?.map((item) => (item.id === updated.id ? updated : item)),
      );
      // The candidate page shows the same flag.
      void queryClient.invalidateQueries({
        queryKey: candidateKeys.detail(updated.candidate.id),
      });
    },
  });
}
