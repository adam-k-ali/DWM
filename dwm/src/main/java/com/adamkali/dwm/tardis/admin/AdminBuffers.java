package com.adamkali.dwm.tardis.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;

/** Length-prefixed list reading for the admin payloads; the buffer no longer provides it. */
final class AdminBuffers {
    private AdminBuffers() {
    }

    static <T> List<T> readList(FriendlyByteBuf buf, Function<FriendlyByteBuf, T> reader) {
        int size = buf.readVarInt();
        List<T> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(reader.apply(buf));
        }
        return list;
    }
}
