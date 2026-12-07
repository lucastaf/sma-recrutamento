import { QueryClient } from '@tanstack/react-query';
import { ApiError } from './api-client';

/**
 * No polling and no automatic refresh: data loads with the page and after the user's own
 * changes. Processing candidates are only updated when the user reloads.
 */
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      refetchOnWindowFocus: false,
      refetchOnReconnect: false,
      refetchInterval: false,
      // A 4xx will not change on retry; a dropped connection might.
      retry: (failureCount, error) =>
        failureCount < 1 &&
        !(
          error instanceof ApiError &&
          error.status >= 400 &&
          error.status < 500
        ),
    },
  },
});
