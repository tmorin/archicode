//! `lenient_links`: a map drops the entries of `links` and `highlight` that no element declares, and says which in `dropped`.
use super::*;
use serde_json::{json, Value};

/// a -calls-> b, a -feeds-> c, b -calls-> c; d links to nothing.
fn map(extra: Value) -> Value {
    let rel = |dest: &str, label: &str| json!({ "destination": dest, "label": label });
    let mut input = json!({
        "viewpoint": "map", "layer": "application",
        "elements": [
            { "reference": "a", "relationships": [rel("b", "calls"), rel("c", "feeds")] },
            { "reference": "b", "relationships": [rel("c", "calls")] },
            { "reference": "c" },
            { "reference": "d" }
        ]
    });
    for (key, value) in extra.as_object().cloned().unwrap_or_default() {
        input[key] = value;
    }
    input
}

fn run(input: &Value) -> Value {
    serde_json::from_str(&compute_json(&input.to_string())).unwrap()
}

fn entry(source: &str, destination: &str, label: &str) -> Value {
    json!({ "source": source, "destination": destination, "label": label })
}

fn item_ids(out: &Value) -> Vec<String> {
    out["items"]
        .as_array()
        .unwrap()
        .iter()
        .map(|i| i["id"].as_str().unwrap().to_string())
        .collect()
}

#[test]
fn without_the_key_an_entry_with_no_relationship_is_refused() {
    let out = run(&map(json!({ "links": [entry("a", "b", "nope")] })));
    assert_eq!(
        out["error"],
        "`links[0]` names a relationship from `a` to `b` with the label `nope`, which does not exist"
    );
    let out = run(&map(
        json!({ "links": [entry("a", "b", "calls")], "lenient_links": false }),
    ));
    assert!(out.get("error").is_none());
    assert!(out.get("dropped").is_none());
}

#[test]
fn an_entry_with_no_relationship_is_dropped_and_listed() {
    let out = run(&map(json!({
        "lenient_links": true,
        "links": [entry("a", "b", "calls"), entry("a", "b", "nope")]
    })));
    assert!(out.get("error").is_none(), "{out}");
    assert_eq!(
        out["dropped"],
        json!({ "links": [entry("a", "b", "nope")] })
    );
    assert_eq!(out["links"].as_array().unwrap().len(), 1);
    assert_eq!(item_ids(&out), ["a", "b"]);
}

#[test]
fn an_unknown_end_is_dropped_not_an_error() {
    let out = run(&map(json!({
        "lenient_links": true,
        "links": [entry("a", "b", "calls"), entry("ghost", "b", "calls"), entry("a", "ghost", "calls")]
    })));
    assert!(out.get("error").is_none(), "{out}");
    assert_eq!(
        out["dropped"]["links"],
        json!([entry("ghost", "b", "calls"), entry("a", "ghost", "calls")])
    );
}

#[test]
fn a_relationship_a_union_input_declares_is_kept() {
    // the union of two plateaus: `e` -> `f` exists only in the part that was removed from the other one
    let mut input = map(json!({ "lenient_links": true, "links": [entry("e", "f", "old")] }));
    input["elements"]
        .as_array_mut()
        .unwrap()
        .extend([
            json!({ "reference": "e", "relationships": [{ "destination": "f", "label": "old", "change": "removed" }] }),
            json!({ "reference": "f" }),
        ]);
    let out = run(&input);
    assert!(out.get("error").is_none(), "{out}");
    assert!(out.get("dropped").is_none(), "{out}");
    assert_eq!(out["links"].as_array().unwrap().len(), 1);
}

#[test]
fn links_all_dropped_draw_the_whole_map() {
    let whole = run(&map(json!({})));
    let out = run(&map(json!({
        "lenient_links": true,
        "links": [entry("a", "b", "nope"), entry("d", "a", "calls")]
    })));
    assert_eq!(out["items"], whole["items"]);
    assert_eq!(out["links"], whole["links"]);
    assert_eq!(
        out["dropped"]["links"],
        json!([entry("a", "b", "nope"), entry("d", "a", "calls")])
    );
}

#[test]
fn a_highlight_entry_dropped_is_listed_and_marks_nothing() {
    let out = run(&map(json!({
        "lenient_links": true,
        "highlight": [entry("a", "b", "nope"), entry("b", "c", "calls")]
    })));
    assert!(out.get("error").is_none(), "{out}");
    assert_eq!(
        out["dropped"],
        json!({ "highlight": [entry("a", "b", "nope")] })
    );
    let marked: Vec<(&str, &str)> = out["links"]
        .as_array()
        .unwrap()
        .iter()
        .filter(|l| l["highlighted"] == true)
        .map(|l| (l["from"].as_str().unwrap(), l["to"].as_str().unwrap()))
        .collect();
    assert_eq!(marked, [("b", "c")]);
}

#[test]
fn the_label_is_compared_as_it_is_without_the_key() {
    let out = run(&map(json!({
        "lenient_links": true,
        "links": [{ "source": "a", "destination": "b", "label": " calls " }, { "source": "a", "destination": "b" }]
    })));
    // the padded label matches `calls`; the entry with no label matches no relationship
    assert_eq!(
        out["dropped"],
        json!({ "links": [{ "source": "a", "destination": "b" }] })
    );
}

#[test]
fn the_technology_layer_drops_what_no_element_backs_and_refuses_what_one_backs() {
    let technology = |links: Value| {
        let mut input = map(json!({ "layer": "technology", "lenient_links": true }));
        input["links"] = links;
        input
    };
    let out = run(&technology(json!([entry("a", "b", "nope")])));
    assert!(out.get("error").is_none(), "{out}");
    assert_eq!(
        out["dropped"],
        json!({ "links": [entry("a", "b", "nope")] })
    );
    let out = run(&technology(json!([entry("a", "b", "calls")])));
    assert_eq!(
        out["error"],
        "links is read in the map of the application layer only"
    );
}

#[test]
fn dangling_in_lists_does_not_name_a_dropped_end() {
    let input = map(json!({
        "lenient_links": true,
        "pinned": ["ghost"],
        "links": [entry("a", "ghost", "calls")]
    }));
    let out = run(&input);
    assert_eq!(out["error"], "dangling reference: ghost");
    assert_eq!(out["dangling"], json!(["ghost"]));
    let strict = map(json!({ "pinned": ["x"], "links": [entry("a", "ghost", "calls")] }));
    assert_eq!(
        dangling_in_lists(&serde_json::from_value::<Input>(strict).unwrap()),
        ["x", "ghost"]
    );
}

#[test]
fn compute_many_carries_dropped_per_view() {
    let mut input = map(json!({
        "lenient_links": true,
        "links": [entry("a", "b", "nope")]
    }));
    input["requests"] = json!([{ "viewpoint": "map" }, { "viewpoint": "overview", "focal": "a" }]);
    let out: Value = serde_json::from_str(&compute_many_json(&input.to_string())).unwrap();
    let views = out["views"].as_array().unwrap();
    assert_eq!(
        views[0]["dropped"],
        json!({ "links": [entry("a", "b", "nope")] })
    );
    assert!(views[1].get("dropped").is_none(), "{}", views[1]);
}
