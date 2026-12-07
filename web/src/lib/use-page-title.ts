import { useEffect } from 'react';

const APP = 'Recruta SMA';

/** Sets the tab title while the page is mounted. */
export function usePageTitle(title: string | undefined) {
  useEffect(() => {
    document.title = title ? `${title} | ${APP}` : APP;
  }, [title]);
}
