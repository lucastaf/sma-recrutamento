import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../api/client';

interface LoadState<T> {
  data: T | undefined;
  error: string | null;
  loading: boolean;
  reload: () => Promise<void>;
}

/**
 * Carrega os dados uma vez, quando a página abre. Não há polling nem atualização automática:
 * quem quiser ver o andamento dos agentes recarrega a página (ou chama `reload`).
 * O `loader` precisa ser estável (useCallback).
 */
export function useLoad<T>(loader: () => Promise<T>): LoadState<T> {
  const [data, setData] = useState<T>();
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const reload = useCallback(async () => {
    try {
      setData(await loader());
      setError(null);
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setLoading(false);
    }
  }, [loader]);

  useEffect(() => {
    setLoading(true);
    void reload();
  }, [reload]);

  return { data, error, loading, reload };
}
