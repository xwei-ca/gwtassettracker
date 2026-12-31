# Project: "gwtassettracker" — A Minimal GWT Application
This is an example GWT application to work with project [Asset Tracker](https://github.com/xwei-ca/assettracker). I will show how to call REST API end point from this small GWT application. 

## What GWT is
**GWT** compiles **Java to JavaScript**. You write Java, and the compiler produces optimized browser JS. It was Google's answer to building rich web apps in Java before modern JS frameworks matured.

**GXT** is a commercial widget library built on GWT (grids, trees, forms) — hence "GWT/GXT" in job descriptions.

Read more from here: [GWT's official overview](https://www.gwtproject.org/overview.html).

## How GWT talks to a backend (worth knowing)
- **GWT-RPC** — GWT's own binary protocol (Java-to-Java)

- `RequestBuilder` — raw AJAX, e.g. `RequestBuilder` with `setHeader("Content-Type","application/json")` calling your REST API

- **RestyGWT / AutoBeans** — JSON binding libraries

We will wire a `RequestBuilder` call from this GWT sample to [Asset Tracker's](https://github.com/xwei-ca/assettracker) `/api/assets` endpoint, to help understanding "GWT frontend calling REST/JSON backend".

---

## Step 1: Understand what GWT actually does
Read the official GWT overview with one question in mind: "What happens to my Java code?"

Key facts to internalize :

- We write **AJAX front-ends in Java**.

- The GWT compiler **cross-compiles Java into optimized JavaScript** that runs in any major browser.

- The compiler does static analysis — dead-code elimination, method inlining — often producing JS **faster than handwritten JavaScript**.

- **We don't need Java on the server**. GWT can talk to any backend via JSON, XML, or its own RPC protocol.

That last point matters for project [Asset Tracker](https://github.com/xwei-ca/assettracker): the Spring Boot backend stays exactly as it is. The GWT client would just call the existing `/api/assets` REST endpoint.

---

## Step 2: Generate the sample GWT project
The old `webAppCreator` is deprecated. The current approach is the `gwt-maven-archetypes` by **Thomas Broyer**.

Read more from [GWT - Getting Started](https://www.gwtproject.org/gettingstarted-v2.html).

Run this in the directory where this sample GWT project locates:
```
bash
mvn archetype:generate \
   -DarchetypeGroupId=net.ltgt.gwt.archetypes \
   -DarchetypeVersion=LATEST \
   -DarchetypeArtifactId=modular-webapp
```
When prompted, use following parameters:

- **groupId:** `com.example.gwtassettracker`

- **artifactId:** `gwtassettracker`

- **version:** `1.0-SNAPSHOT`

- **package:** `com.example.gwtassettracker`

- **module-short-name:** `AssetTrackerGWT`

The terminal should look like:
```
[INFO] Using property: module = App
Define value for property 'groupId': com.example.gwtassettracker
Define value for property 'artifactId': gwtassettracker
Define value for property 'version' 1.0-SNAPSHOT: 1.0-SNAPSHOT
Define value for property 'package' com.example.gwtassettracker: com.example.gwtassettracker
Define value for property 'module-short-name' app: AssetTrackerGWT
Confirm properties configuration:
module: App
groupId: com.example.gwtassettracker
artifactId: gwtassettracker
version: 1.0-SNAPSHOT
package: com.example.gwtassettracker
module-short-name: AssetTrackerGWT
 Y: 
```
Enter **Y** to continue and it generates a multi-module Maven project with **client**, **server**, and **shared** modules — the modern separation of concerns .

**What to notice**: open the `gwtassettracker-client` module's `pom.xml`. You'll see `gwt-user` and `gwt-dev` dependencies. The client module is where your Java-to-JS code lives.

---

## Step 3: Run it and see the compiled output
Open two terminals from the generated project root:

From terminal 1 — we start the GWT code server (for dev):
```
mvn gwt:codeserver -pl *-client -am
```

From terminal 2 — we start the backend server on port 9080 (`-Djetty.http.port=9080`), so it won't conflict with the **Asset Tracker** application, which runs on port 8080.
```
mvn -Djetty.http.port=9080 jetty:run -pl *-server -am -Denv=dev
```
Open the URL it prints (i.e. `http://localhost:9080/`). The sample GWT app should show up.

**The "aha" moment**: look inside `target/` (or `war/`) for **compiled** `.js` **files**. Open one and search for a class name from the Java source. We'll find it — the Java class, transformed into JavaScript, with obfuscated variable names and optimizations applied. That's the whole magic of GWT in one observation.

---

## Step 4: Modify the sample to call Asset Tracker REST API end point

Open `gwtassettracker-server\src\main\webapp\index.html`, add Asset Tracker REST API components in the html table:
```
    <table align="center">
      <tr>
        <td colspan="2" style="font-weight:bold;">Please enter your name:</td>        
      </tr>
      <tr>
        <td id="nameFieldContainer"></td>
        <td id="sendButtonContainer"></td>
      </tr>
      <tr>
        <td colspan="2" style="color:red;" id="errorLabelContainer"></td>
      </tr>
      <tr>
      	<td id="spacer">&nbsp;</td>
      </tr>
      <tr>
        <td id="assetTrackerApiUrlContainer"></td>
        <td id="assetTrackerApiButtonContainer"></td>
      </tr>
      <tr>
        <td colspan="2" style="color:blue;" id="assetTrackerApiResultsLabelContainer"></td>
      </tr>
    </table>
```

In the `gwtassettracker-client` module, find the entry point class `gwtassettracker-client\src\main\java\com\example\gwtassettracker\App.java`. Add code to handle the Asset Tracker REST API call.

Because we added a textbox to enter the REST API url (the default value is `http://localhost:8080/api/assets`), so we need to add Url validation method in class `gwtassettracker-shared\src\main\java\com\example\gwtassettracker\FieldVerifier.java`:
```
	/**
	 * Verifies that the specified URL is valid.
	 * 
	 * Because GWT compiles Java to JavaScript, using the GWT-specific RegExp class 
	 * allows you to perform fast, client-side syntax validation
	 * 
	 * @param url the name to validate
	 * @return true if valid, false if invalid
	 */
	public static boolean isValidUrl(String url) {
        if (url == null) {
            return false;
        }
		
		// Regex matching standard HTTP/HTTPS/FTP URLs
		String URL_PATTERN = "^((ftp|http|https)://[\\w@.\\-\\_]+(:\\d{1,5})?(/[\\w#!:.?+=&%@!\\_\\-/]+)*){1}$";
		RegExp regex = RegExp.compile(URL_PATTERN);
		
        return regex.test(url);
	}
```
Notice that we need to use **client-side** url validation because **GWT compiles Java to JavaScript**, so the **server-side approching won't work**.

**Important**: add the **GWT JSON module** to `gwtassettracker-client\src\main\module.gwt.xml` because we will deal with json data from Asset Tracker REST API call in `gwtassettracker-client\src\main\java\com\example\gwtassettracker\App.java`:
```
  <!-- Add this line to handle JSONValue, JSONObject, etc. -->
  <inherits name='com.google.gwt.json.JSON'/>
```
Missing this part will result **"No source code is available for type com.google.gwt.json.client.JSONValue"** error.

Recompile (or let the code server hot-reload). The Asset Tracker REST API components appear in the browser — and they were written in **Java**, not JavaScript.

**What to notice**: you used `com.google.gwt.user.client.Window` — a GWT class that maps to the browser's `window` object. The GWT SDK provides Java APIs for browser features.

---

## Step 5: The crucial part — call Asset Tracker REST API from GWT
This connects this GWT application to the assettracker project. In the GWT client module (`gwtassettracker-client\src\main\java\com\example\gwtassettracker\App.java`), use `RequestBuilder` to call assettracker's Spring Boot REST endpoint.
```
java
import com.google.gwt.http.client.*;
import com.google.gwt.json.client.*;

/**
* Call the Asset Tracker Api from the txtAssetTrackerApiUrl to the server and wait for a response.
*/
private void callAssetTrackerApi() {
    // First, we validate the input.
    errorLabel.setText("");
    assetTrackerApiResultsLabel.setText("");
    String url = assetTrackerApiUrl.getText();
    if (!FieldVerifier.isValidUrl(url)) {
        errorLabel.setText("Please provide a valid URL.");
        return;
    }
    
    RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, url);
    try {
        builder.sendRequest(null, new RequestCallback() {
            public void onResponseReceived(Request request, Response response) {
                if (200 == response.getStatusCode()) {
                    // response.getText() is your JSON string
                    JSONValue json = JSONParser.parseStrict(response.getText());
                    // Now you have the data — render it however you like
                    // The returned json could be non-array
                    assetTrackerApiResultsLabel.setText("Got results from REST API:\n" + json);
                }else {
                    errorLabel.setText("The results returned: " + response.getText());
                }
            }
            public void onError(Request request, Throwable exception) {
                errorLabel.setText("Error: " + exception.getMessage());
            }
        });
    } catch (RequestException e) {
        errorLabel.setText("Request failed: " + e.getMessage());
    }
}
```
**Important: CORS**. Since the GWT dev server and Spring Boot run on different ports, we'll hit a cross-origin request. Two options:

1. **Add CORS to Spring Boot** (simplest for learning): in `AssetController`, add `@CrossOrigin(origins = "*")` — or better, configure it properly in a `WebMvcConfigurer`.

2. **Use a server-side proxy** in the GWT server module .

For a quick experiment, option 1 is fine. In production, we'd configure allowed origins properly.

Please refer to [Asset Tracker's Phase 3.md](https://github.com/xwei-ca/assettracker/blob/main/help/Phase%203.md) for more details.

**What we've just done**: GWT client (Java compiled to JS) → AJAX → REST/JSON → Spring Boot → database.

---

## Step 6: Understand GWT-RPC vs REST
GWT has its own binary RPC protocol (`GWT-RPC`) that serializes Java objects directly between client and server.

- **GWT-RPC**: Java-to-Java, binary, fast, but ties client and server to GWT.

- `RequestBuilder` **+ JSON**: standard AJAX, works with any backend (Asset Tracker Spring Boot REST API as example).

- **GXT** (Sencha) is a commercial widget library built on GWT — grids, charts, forms . If something says "GWT/GXT," most likely it means a Sencha GXT application.

We've now used the `RequestBuilder` + JSON approach, which is the most transferable skill — it works regardless of backend.
