use tauri::{
    plugin::{Builder, TauriPlugin},
    Manager, Runtime,
};

pub use models::*;

#[cfg(mobile)]
mod mobile;

mod commands;
mod error;
mod models;

pub use error::{BackpressedError, Result};

#[cfg(mobile)]
use mobile::Backpressed;

/// Extensions to [`tauri::App`], [`tauri::AppHandle`] and [`tauri::Window`] to access backpressed APIs.
pub trait BackpressedExt<R: Runtime> {
    #[cfg(mobile)]
    fn backpressed(&self) -> &Backpressed<R>;
}

impl<R: Runtime, T: Manager<R>> crate::BackpressedExt<R> for T {
    #[cfg(mobile)]
    fn backpressed(&self) -> &Backpressed<R> {
        self.state::<Backpressed<R>>().inner()
    }
}

/// Initializes the plugin.
pub fn init<R: Runtime>() -> TauriPlugin<R> {
    Builder::new("backpressed")
        .invoke_handler(tauri::generate_handler![commands::resolve_backpressed,])
        .setup(|_app, _api| {
            #[cfg(mobile)]
            {
                let backpressed = mobile::init(_app, _api)?;
                _app.manage(backpressed);
            }
            Ok(())
        })
        .build()
}
