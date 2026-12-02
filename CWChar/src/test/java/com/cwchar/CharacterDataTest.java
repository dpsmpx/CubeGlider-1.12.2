package com.cwchar;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterDataTest {
    @Test
    public void clampsEveryAppearanceIndex() {
        CharacterData d = new CharacterData();
        d.cls = -1; d.gender = 2; d.hair = 5;
        d.hairColor = 10; d.skin = -1; d.face = 4;
        d.clamp();
        assertEquals(3, d.cls);
        assertEquals(0, d.gender);
        assertEquals(0, d.hair);
        assertEquals(0, d.hairColor);
        assertEquals(7, d.skin);
        assertEquals(0, d.face);
    }

    @Test
    public void networkAndNbtRoundTrip() {
        CharacterData d = new CharacterData();
        d.created = true;
        d.cls = 2; d.gender = 1; d.hair = 4;
        d.hairColor = 9; d.skin = 6; d.face = 3;
        ByteBuf buf = Unpooled.buffer();
        try {
            d.toBytes(buf);
            assertEquals(7, buf.readableBytes());
            assertData(d, CharacterData.fromBytes(buf));
            assertEquals(0, buf.readableBytes());
        } finally {
            buf.release();
        }
        assertData(d, CharacterData.readNBT(d.writeNBT()));
        assertData(d, d.copy());
    }

    private static void assertData(CharacterData a, CharacterData b) {
        assertEquals(a.created, b.created);
        assertEquals(a.cls, b.cls);
        assertEquals(a.gender, b.gender);
        assertEquals(a.hair, b.hair);
        assertEquals(a.hairColor, b.hairColor);
        assertEquals(a.skin, b.skin);
        assertEquals(a.face, b.face);
    }
}
