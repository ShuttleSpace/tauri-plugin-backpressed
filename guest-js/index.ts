import { addPluginListener, invoke, type PluginListener } from '@tauri-apps/api/core';

export type BackpressedSource = 'android_back_button' | 'ios_back_forward';

export interface BackpressedEvent {
  requestId: string;
  source: BackpressedSource;
  url?: string;
  canGoBack?: boolean;
}

export interface ResolveBackpressedArgs extends Record<string, unknown> {
  requestId: string;
  handled: boolean;
}

export async function resolveBackpressed(args: { args: ResolveBackpressedArgs }): Promise<void> {
  await invoke('plugin:backpressed|resolve_backpressed', args);
}

export function onBackpressed(
  handler: (event: BackpressedEvent) => boolean | Promise<boolean>,
): Promise<PluginListener> {
  return addPluginListener<BackpressedEvent>('backpressed', 'backpressed', (payload) => {
    void (async () => {
      let handled = false;
      try {
        handled = await handler(payload);
      } catch (error) {
        console.warn('[onBackpressed]', error)
        handled = false;
      }

      await resolveBackpressed({
        args: {
          requestId: payload.requestId,
          handled,
        }
      });
    })();
  });
}
