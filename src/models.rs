use serde::{Deserialize, Serialize};

#[derive(Debug, Deserialize, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct BackpressedEvent {
    pub request_id: String,
    pub source: BackpressedSource,
    pub url: Option<String>,
    pub can_go_back: Option<bool>,
}

#[derive(Debug, Deserialize, Serialize)]
pub enum BackpressedSource {
    #[serde(rename = "android_back_button")]
    Android,
    #[serde(rename = "ios_back_forward")]
    Ios,
}

#[derive(Debug, Deserialize, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct ResolveBackpressedArgs {
    pub request_id: String,
    pub handled: bool,
}
