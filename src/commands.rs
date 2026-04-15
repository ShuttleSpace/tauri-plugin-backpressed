use tauri::Runtime;

use crate::{ResolveBackpressedArgs, Result};

#[cfg(mobile)]
use crate::BackpressedExt;

#[cfg(mobile)]
#[tauri::command]
pub(crate) async fn resolve_backpressed<R: Runtime>(
    app: tauri::AppHandle<R>,
    args: ResolveBackpressedArgs,
) -> Result<()> {
    app.backpressed().resolve_backpressed(args)
}
