package com.vaadinfreecomponentskit.kit.upload;

import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.UploadI18N;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.component.upload.StartedEvent;

import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * A production-ready Free file upload component extending Vaadin's Upload.
 * It provides built-in progress tracking via the standard Upload UI,
 * a default MemoryBuffer for simple single-file handling, and crucially,
 * server-side MIME type validation to complement the client-side checks.
 */
public class FreeUpload extends Upload {

    private final MemoryBuffer buffer;
    private final Set<String> acceptedMimeTypes = new HashSet<>();

    public FreeUpload() {
        this(new MemoryBuffer());
    }

    private FreeUpload(MemoryBuffer buffer) {
        super(buffer);
        this.buffer = buffer;

        // Server-side validation to ensure security and prevent bypass of client-side rules
        addStartedListener(this::onUploadStarted);
    }

    private void onUploadStarted(StartedEvent event) {
        if (!acceptedMimeTypes.isEmpty() && !acceptedMimeTypes.contains(event.getMIMEType())) {
            interruptUpload();
        }
    }

    /**
     * Sets the maximum file size (in bytes) and automatically configures standard error messaging
     * if not already configured. This ensures oversized files fail visibly instead of being dropped silently.
     *
     * @param maxFileSize maximum file size in bytes
     */
    @Override
    public void setMaxFileSize(int maxFileSize) {
        super.setMaxFileSize(maxFileSize);

        UploadI18N i18n = getI18n();
        if (i18n == null) {
            i18n = new UploadI18N();
        }

        UploadI18N.Error error = i18n.getError();
        if (error == null) {
            error = new UploadI18N.Error();
        }

        // Only set default if not already overridden
        if (error.getFileIsTooBig() == null || error.getFileIsTooBig().isEmpty()) {
            error.setFileIsTooBig("File is too big");
        }

        i18n.setError(error);
        setI18n(i18n);
    }

    /**
     * Sets the accepted MIME types for both client-side filtering and server-side validation.
     *
     * @param mimeTypes array of accepted MIME types (e.g., "image/png", "application/pdf")
     */
    public void setAcceptedMimeTypes(String... mimeTypes) {
        this.acceptedMimeTypes.clear();
        if (mimeTypes != null && mimeTypes.length > 0) {
            this.acceptedMimeTypes.addAll(Arrays.asList(mimeTypes));
            setAcceptedFileTypes(mimeTypes); // Client-side check
        } else {
            setAcceptedFileTypes();
        }

        // Ensure standard error messaging is configured
        UploadI18N i18n = getI18n();
        if (i18n == null) {
            i18n = new UploadI18N();
        }

        UploadI18N.Error error = i18n.getError();
        if (error == null) {
            error = new UploadI18N.Error();
        }

        // Only set default if not already overridden
        if (error.getIncorrectFileType() == null || error.getIncorrectFileType().isEmpty()) {
            error.setIncorrectFileType("Incorrect file type");
        }

        i18n.setError(error);
        setI18n(i18n);
    }

    /**
     * Retrieves the input stream of the uploaded file.
     *
     * @return the InputStream of the file, or an empty stream if no file was uploaded
     */
    public InputStream getInputStream() {
        return buffer.getInputStream();
    }

    /**
     * Retrieves the name of the uploaded file.
     *
     * @return the file name, or empty string if none
     */
    public String getFileName() {
        return buffer.getFileName();
    }

    /**
     * Exposes the underlying MemoryBuffer.
     *
     * @return the memory buffer used by this upload component
     */
    public MemoryBuffer getBuffer() {
        return buffer;
    }
}
