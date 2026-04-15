use serde::de::DeserializeOwned;
use tauri::{
    plugin::{PluginApi, PluginHandle},
    AppHandle, Runtime,
};

use crate::models::ResolveBackpressedArgs;

#[cfg(target_os = "ios")]
tauri::ios_plugin_binding!(init_plugin_backpressed);

// initializes the Kotlin or Swift plugin classes
pub fn init<R: Runtime, C: DeserializeOwned>(
    _app: &AppHandle<R>,
    api: PluginApi<R, C>,
) -> crate::Result<Backpressed<R>> {
    #[cfg(target_os = "android")]
    let handle = api.register_android_plugin("io.shuttle.backpressed", "BackpressedPlugin")?;
    #[cfg(target_os = "ios")]
    let handle = api.register_ios_plugin(init_plugin_backpressed)?;
    Ok(Backpressed(handle))
}

/// Access to the backpressed native APIs.
pub struct Backpressed<R: Runtime>(PluginHandle<R>);

impl<R: Runtime> Backpressed<R> {
    pub fn resolve_backpressed(&self, args: ResolveBackpressedArgs) -> crate::Result<()> {
        self.0
            .run_mobile_plugin("resolveBackpressed", args)
            .map_err(Into::into)
    }
}
