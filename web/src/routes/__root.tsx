import type { QueryClient } from '@tanstack/react-query';
import {
  createRootRouteWithContext,
  Outlet,
  useRouterState,
} from '@tanstack/react-router';
import { motion } from 'motion/react';
import { EASE_OUT } from '@/components/motion';
import { NotFoundState } from '@/components/not-found-state';
import { RouteError } from '@/components/route-error';
import { TopBar } from '@/components/top-bar';

/** Each page rises in softly when the path changes. */
function AnimatedOutlet() {
  const pathname = useRouterState({ select: (s) => s.location.pathname });
  return (
    <motion.div
      key={pathname}
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.32, ease: EASE_OUT }}
      className="flex flex-1 flex-col"
    >
      <Outlet />
    </motion.div>
  );
}

function RootLayout() {
  return (
    <div className="flex min-h-svh flex-col">
      <a
        href="#conteudo"
        className="sr-only focus:not-sr-only focus:fixed focus:top-3 focus:left-3 focus:z-50 focus:rounded-lg focus:bg-primary focus:px-3 focus:py-2 focus:text-sm focus:text-primary-foreground"
      >
        Pular para o conteúdo
      </a>
      <TopBar />
      <main
        id="conteudo"
        className="mx-auto flex w-full max-w-6xl flex-1 flex-col px-4 pb-16 md:px-6"
      >
        <AnimatedOutlet />
      </main>
      <footer className="px-4 pb-6 text-center text-xs text-muted-foreground">
        Projeto acadêmico: sistema multiagente de recrutamento e seleção.
      </footer>
    </div>
  );
}

export const Route = createRootRouteWithContext<{
  queryClient: QueryClient;
}>()({
  component: RootLayout,
  notFoundComponent: () => <NotFoundState />,
  errorComponent: RouteError,
});
