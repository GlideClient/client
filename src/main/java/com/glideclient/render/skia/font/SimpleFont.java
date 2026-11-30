package com.glideclient.render.skia.font;

import io.github.humbleui.skija.FontMgr;
import io.github.humbleui.skija.Typeface;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.ByteBuffer;

public class SimpleFont implements FontSource {
    private ByteBuffer buffer;
    private Typeface typeface;
    private io.github.humbleui.skija.Data data;
    private Data fontData;

    private static final Logger logger = LogManager.getLogger();

    public void init(ByteBuffer buffer) {
        this.buffer = buffer;

        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        data = io.github.humbleui.skija.Data.makeFromBytes(bytes);
        typeface = FontMgr.getDefault().makeFromData(data);
        assert typeface != null;
        fontData = new FontSource.Data(
                typeface.getVariationAxes(),
                typeface.getVariations(),
                typeface.getFamilyName(),
                typeface.getFamilyNames()
        );
    }

    @Override
    public Typeface getTypeface() {
        return typeface;
    }
}