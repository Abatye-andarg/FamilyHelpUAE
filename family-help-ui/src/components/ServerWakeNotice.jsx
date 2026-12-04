import { useEffect, useState } from 'react';
import { wakeServer } from '../services/api';

// Shown while an API request is slow, which on the free host means the server is waking up.
const ServerWakeNotice = () => {
  const [slow, setSlow] = useState(false);

  useEffect(() => {
    const onSlow = (event) => setSlow(event.detail);
    window.addEventListener('API_SLOW', onSlow);
    wakeServer();
    return () => window.removeEventListener('API_SLOW', onSlow);
  }, []);

  if (!slow) return null;

  return (
    <div className="server-wake-notice" role="status" aria-live="polite">
      <span className="server-wake-spinner" aria-hidden="true" />
      Waking up the server. It sleeps when idle on free hosting, so this can take up to a minute.
    </div>
  );
};

export default ServerWakeNotice;
