//! `compute_many`: several views of one model in one call. The oracle is `compute_json` on the input merged with each request, byte for byte.
use super::*;
use serde_json::{json, Value};

fn rel(dest: &str, label: &str) -> Value {
    json!({ "destination": dest, "label": label })
}

/// sys{a, b, lonely}, other{b{c}}, ext. a -calls-> other.b.c, a -feeds-> b, b -calls-> other.b.c, ext -pushes-> b.
fn application(extra: Value) -> Value {
    let mut input = json!({
        "viewpoint": "overview", "layer": "application", "focal": "sys.a",
        "elements": [
            { "reference": "sys", "parent": true },
            { "reference": "sys.a", "relationships": [rel("other.b.c", "calls"), rel("sys.b", "feeds")] },
            { "reference": "sys.b", "relationships": [rel("other.b.c", "calls")] },
            { "reference": "sys.lonely" },
            { "reference": "other", "parent": true },
            { "reference": "other.b", "parent": true },
            { "reference": "other.b.c" },
            { "reference": "ext", "relationships": [rel("sys.b", "pushes")] }
        ]
    });
    for (key, value) in extra.as_object().cloned().unwrap_or_default() {
        input[key] = value;
    }
    input
}

fn technology() -> Value {
    json!({
        "viewpoint": "map", "layer": "technology", "opened": ["env"],
        "elements": [
            { "reference": "env", "parent": true },
            { "reference": "env.n", "parent": true },
            { "reference": "env.n.k" },
            { "reference": "env.m", "relationships": [rel("env.n.k", "uses")] }
        ]
    })
}

fn many(input: &Value, requests: Value) -> Value {
    let mut request = input.clone();
    request["requests"] = requests;
    serde_json::from_str(&compute_many_json(&request.to_string())).unwrap()
}

/// What `compute` answers for the input merged with the request, as text.
fn one_compute(input: &Value, request: &Value) -> String {
    let mut one = input.clone();
    for key in ["focal", "viewpoint"] {
        if !request[key].is_null() {
            one[key] = request[key].clone();
        }
    }
    compute_json(&one.to_string())
}

/// Every request answers what `compute` answers, byte for byte (the views are compared as the text `compute` writes).
fn assert_equals_compute(input: &Value, requests: &[Value]) {
    let mut request = input.clone();
    request["requests"] = json!(requests);
    let text = compute_many_json(&request.to_string());
    let answer: Value = serde_json::from_str(&text).unwrap();
    assert!(answer.get("error").is_none(), "{answer}");
    assert_eq!(answer["version"], CONTRACT_VERSION);
    let views = answer["views"].as_array().unwrap();
    assert_eq!(views.len(), requests.len());
    let expected: Vec<String> = requests.iter().map(|r| one_compute(input, r)).collect();
    assert_eq!(
        text,
        format!(
            "{{\"version\":{CONTRACT_VERSION},\"views\":[{}]}}",
            expected.join(",")
        )
    );
}

fn every_request() -> Vec<Value> {
    let mut requests = vec![json!({}), json!({ "focal": null, "viewpoint": null })];
    for focal in ["sys", "sys.a", "sys.b", "sys.lonely", "other.b.c", "ext"] {
        for viewpoint in ["overview", "detailed", "deep"] {
            requests.push(json!({ "focal": focal, "viewpoint": viewpoint }));
        }
        requests.push(json!({ "focal": focal }));
    }
    // an error view among the others
    requests.push(json!({ "focal": "nowhere" }));
    requests.push(json!({ "viewpoint": "sideways" }));
    requests
}

#[test]
fn it_answers_what_compute_answers_for_every_request_in_every_viewpoint() {
    for viewpoint in ["overview", "detailed", "deep"] {
        let input = application(json!({ "viewpoint": viewpoint }));
        assert_equals_compute(&input, &every_request());
    }
}

#[test]
fn it_answers_what_compute_answers_through_a_facet_and_says_its_warnings_in_each_view() {
    let facets = [
        json!({ "name": "no-calls", "actions": [{ "operator": "REMOVE", "json_path": "$.application..relationships[?(@.label == 'calls')]" }] }),
        json!({ "name": "no-b", "actions": [{ "operator": "REMOVE", "json_path": "$.application..elements[?(@.id == 'b')]" }] }),
        json!({ "name": "no-sys", "hide_unlinked": true, "actions": [{ "operator": "REMOVE", "json_path": "$.application..elements[?(@.id == 'sys')]" }] }),
    ];
    for facet in facets {
        let input = application(json!({ "facet": facet }));
        assert_equals_compute(&input, &every_request());
    }
}

#[test]
fn it_answers_what_compute_answers_for_a_comparison() {
    let mut input = application(json!({}));
    for element in input["elements"].as_array_mut().unwrap() {
        element["change"] = json!(if element["reference"] == "sys.b" {
            "removed"
        } else {
            "none"
        });
    }
    assert_equals_compute(&input, &every_request());
    input["only_changes"] = json!(true);
    assert_equals_compute(&input, &every_request());
}

#[test]
fn it_answers_what_compute_answers_for_a_map_and_gives_the_dangling_entries() {
    let input = technology();
    assert_equals_compute(&input, &[json!({}), json!({ "viewpoint": "map" })]);
    let mut dangling = technology();
    dangling["pinned"] = json!(["gone"]);
    let answer = many(&dangling, json!([{}, { "viewpoint": "map" }]));
    assert_eq!(answer["views"][0]["dangling"], json!(["gone"]));
    assert_equals_compute(&dangling, &[json!({}), json!({ "viewpoint": "map" })]);
}

#[test]
fn a_request_does_not_leave_anything_to_the_next_one() {
    let input = application(json!({}));
    let alone = one_compute(
        &input,
        &json!({ "focal": "sys.b", "viewpoint": "detailed" }),
    );
    let answer = many(
        &input,
        json!([
            { "focal": "sys", "viewpoint": "deep" },
            { "focal": "nowhere" },
            { "focal": "sys.b", "viewpoint": "detailed" }
        ]),
    );
    assert!(answer["views"][1].get("error").is_some());
    assert_eq!(answer["views"][2].to_string(), alone);
}

#[test]
fn no_request_is_no_view() {
    assert_eq!(
        many(&application(json!({})), json!([])),
        json!({ "version": CONTRACT_VERSION, "views": [] })
    );
}

#[test]
fn what_cannot_be_read_is_the_one_error() {
    let error = |answer: &Value| answer["error"].as_str().unwrap().to_string();
    let input = application(json!({}));
    let text = |request: &Value| compute_many_json(&request.to_string());
    assert!(
        error(&serde_json::from_str(&compute_many_json("{")).unwrap()).starts_with("invalid input")
    );
    assert!(
        error(&serde_json::from_str(&compute_many_json("[]")).unwrap())
            .contains("missing field `requests`")
    );
    assert!(
        error(&serde_json::from_str(&text(&input)).unwrap()).contains("missing field `requests`")
    );
    // another key than focal and viewpoint is invalid input
    for key in ["layer", "facet", "elements", "opened", "other"] {
        let answer = many(&input, json!([{ "focal": "sys", key: [] }]));
        assert!(
            error(&answer).starts_with("invalid input"),
            "{key}: {answer}"
        );
        assert!(error(&answer).contains(key), "{key}: {answer}");
        assert!(answer.get("views").is_none());
    }
    assert!(error(&many(&input, json!({}))).starts_with("invalid input"));
    assert!(error(&many(&input, json!([{ "focal": 1 }]))).starts_with("invalid input"));
    // the input that compute refuses is refused as it does
    let mut change = input.clone();
    change["elements"][0]["change"] = json!("sideways");
    let one = compute_json(&change.to_string());
    let answer = many(&change, json!([{}]));
    assert_eq!(
        answer["error"],
        serde_json::from_str::<Value>(&one).unwrap()["error"]
    );
    let mut facet = input;
    facet["facet"] =
        json!({ "name": "bad", "actions": [{ "operator": "REMOVE", "json_path": "$[" }] });
    let one: Value = serde_json::from_str(&compute_json(&facet.to_string())).unwrap();
    let answer = many(&facet, json!([{}]));
    assert!(one.get("error").is_some());
    assert_eq!(answer["error"], one["error"]);
}
