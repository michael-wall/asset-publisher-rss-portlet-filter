package com.mw.rss.filter;

import com.liferay.asset.publisher.constants.AssetPublisherPortletKeys;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Validator;

import java.io.IOException;
import java.util.Map;

import javax.portlet.PortletException;
import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;
import javax.portlet.filter.FilterChain;
import javax.portlet.filter.FilterConfig;
import javax.portlet.filter.PortletFilter;
import javax.portlet.filter.ResourceFilter;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

@Component(
	property = {
		"javax.portlet.name=" + AssetPublisherPortletKeys.ASSET_PUBLISHER,
		"service.ranking:Integer=100"
	},
	service = PortletFilter.class
)
public class AssetPublisherPortletFilter implements ResourceFilter {
	
	@Activate
    protected void activate(Map<String, Object> properties) throws Exception {		
		if (_log.isInfoEnabled()) _log.info("Activated");
	}

	@Override
	public void destroy() {
	}

	@Override
	public void doFilter(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse,
			FilterChain filterChain)
		throws IOException, PortletException {
		
		String resourceID = GetterUtil.getString(resourceRequest.getResourceID());
		boolean isRSS = resourceID.equals("getRSS");
		
		if (!isRSS) {
			filterChain.doFilter(resourceRequest, resourceResponse);
			
			return;
		}
		
		BufferedResourceResponseWrapper resourceResponseWrapper = new BufferedResourceResponseWrapper(resourceResponse);
		
		filterChain.doFilter(resourceRequest, resourceResponseWrapper);
		
		String originalXML = resourceResponseWrapper.getContent();
		
		String modifiedXML = null;
		
		try {
			modifiedXML = replaceFieldValues(originalXML);
		} catch (Exception e) {
			_log.info(e.getClass() + ": " + e.getMessage(), e);
		}
		
		if (Validator.isNull(modifiedXML)) {
			resourceResponse.getWriter().write(originalXML);
		} else {
			resourceResponse.getWriter().write(modifiedXML);	
		}
	}
	
	private String replaceFieldValues(String text) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true); // important because your XML uses namespaces
		DocumentBuilder builder = factory.newDocumentBuilder();
		Document doc = builder.parse(new java.io.ByteArrayInputStream(text.getBytes("UTF-8")));
		
		// Replace all <dc:creator> content with "NA"
		NodeList dcCreators = doc.getElementsByTagNameNS("http://purl.org/dc/elements/1.1/", "creator");
		for (int i = 0; i < dcCreators.getLength(); i++) {
		    dcCreators.item(i).setTextContent("NA");
		}
		
		// Replace all <author><name> content with "NA"
		NodeList authors = doc.getElementsByTagName("author");
		for (int i = 0; i < authors.getLength(); i++) {
		    Element author = (Element) authors.item(i);
		    NodeList names = author.getElementsByTagName("name");
		    for (int j = 0; j < names.getLength(); j++) {
		        names.item(j).setTextContent("NA");
		    }
		}		
		
		// Convert back to string
		TransformerFactory tf = TransformerFactory.newInstance();
		Transformer transformer = tf.newTransformer();
		java.io.StringWriter writer = new java.io.StringWriter();
		transformer.transform(new DOMSource(doc), new StreamResult(writer));
		String modifiedXml = writer.toString();		
		
		return modifiedXml;
	}

	@Override
	public void init(FilterConfig filterConfig) throws PortletException {
	}

	private static final Log _log = LogFactoryUtil.getLog(AssetPublisherPortletFilter.class);
}