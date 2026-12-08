package com.sivamani.qrinvite.core;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.sivamani.qrinvite.config.AppProperties;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

@Service
public class QrService {
    private final AppProperties props;

    public QrService(AppProperties props) {
        this.props = props;
    }

    /** The URL inside every QR. Guests' phones open it; the gate scanner extracts the token from it. */
    public String inviteUrl(String token) {
        String base = props.baseUrl().endsWith("/") ? props.baseUrl().substring(0, props.baseUrl().length() - 1) : props.baseUrl();
        return base + "/i/" + token;
    }

    public byte[] png(String token, int size) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(inviteUrl(token), BarcodeFormat.QR_CODE, size, size,
                    Map.of(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M, EncodeHintType.MARGIN, 2));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (WriterException e) {
            throw new IllegalStateException("Could not encode QR", e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
