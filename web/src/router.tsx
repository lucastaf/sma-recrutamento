import { createRouter } from '@tanstack/react-router';
import { NotFoundState } from './components/not-found-state';
import { RouteError } from './components/route-error';
import { queryClient } from './lib/query-client';
import { routeTree } from './routeTree.gen';

export const router = createRouter({
  routeTree,
  context: { queryClient },
  defaultPreload: 'intent',
  // Data comes from TanStack Query; the router should not hold its own stale copy.
  defaultPreloadStaleTime: 0,
  scrollRestoration: true,
  defaultErrorComponent: RouteError,
  defaultNotFoundComponent: () => <NotFoundState />,
});

declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router;
  }
}
