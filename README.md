## Introduction ##
- This is an OSGi based Portlet Filter for the Asset Publisher widget that intercepts requests to the RSS feed of the Asset Publisher widget and modifies the response returned to the user.
- It replaces all occurrences of
```
<dc:creator>User Name Here</dc:creator>
```
with
```
<dc:creator>NA</dc:creator>
```
- It replaces all occurrences of
```
<author>
  <name>User Name Here</name>
</author>
```
with
```
<author>
  <name>NA</name>
</author>
```
## Setup ##
- Build and deploy the OSGi module com.mw.rss.filter-1.0.0.jar.
- Check the logs to confirm the module deployed successfully.
- Access an RSS Feed from an occurrence of the Asset Publisher widget and check the output.

## Environment ##
- The module was built and tested with 2025.Q1.0 (Liferay Workspace gradle.properties > liferay.workspace.product = dxp-2025.q1.0-lts)
- JDK 21 is expected for both compile time and runtime.

## Notes ##
- This is a ‘proof of concept’ that is being provided ‘as is’ without any support coverage or warranty.
