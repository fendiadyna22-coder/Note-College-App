// ─── Model: Tag ───────────────────────────────────────────────────────────────

use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Serialize, Deserialize, PartialEq)]
pub struct Tag {
    pub id:    i64,
    pub name:  String,
    pub color: String,
}

impl Tag {
    pub fn new(name: impl Into<String>) -> Self {
        Self {
            id:    0,
            name:  name.into(),
            color: "#818CF8".to_string(),
        }
    }
}
