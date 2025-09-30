package com.mw.rss.filter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

import javax.portlet.ResourceResponse;
import javax.portlet.filter.ResourceResponseWrapper;
import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;

public class BufferedResourceResponseWrapper extends ResourceResponseWrapper {

    private ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
    private PrintWriter writer;
    private ServletOutputStream outputStream;

    public BufferedResourceResponseWrapper(ResourceResponse response) {
        super(response);
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        if (writer == null) {
            writer = new PrintWriter(byteStream, true);
        }
        return writer;
    }

    public ServletOutputStream getPortletOutputStream() throws IOException {
        if (outputStream == null) {
            outputStream = new ServletOutputStream() {

                @Override
                public void write(int b) throws IOException {
                    byteStream.write(b);
                }

                @Override
                public boolean isReady() {
                    return true; // always ready
                }

                @Override
                public void setWriteListener(WriteListener writeListener) {
                    // not used in this wrapper
                }
            };
        }
        return outputStream;
    }

    public byte[] getBytes() throws IOException {
        if (writer != null) writer.flush();
        return byteStream.toByteArray();
    }

    public String getContent() throws IOException {
        return new String(getBytes(), getCharacterEncoding());
    }
}