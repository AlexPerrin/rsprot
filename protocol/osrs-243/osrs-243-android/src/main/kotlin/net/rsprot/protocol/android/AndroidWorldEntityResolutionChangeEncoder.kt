package net.rsprot.protocol.android

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.common.client.OldSchoolClientType
import net.rsprot.protocol.internal.game.outgoing.info.worldentityinfo.encoder.WorldEntityResolutionChangeEncoder

public class AndroidWorldEntityResolutionChangeEncoder : WorldEntityResolutionChangeEncoder {
    override val clientType: OldSchoolClientType = OldSchoolClientType.ANDROID

    override fun encodeAddition(
        buffer: JagByteBuf,
        id: Int,
        sizeX: Int,
        sizeZ: Int,
        priority: Int,
    ): Int {
        // 243.3 add record (WORLDENTITY_INFO_V7, Ghidra 0x518760), after the index: [type p2a1][ext flag p1a2][priority p1a2]
        // [sizeX << 4 | sizeZ p1a2].
        buffer.p2Alt1(id)
        val flagWriteIndex = buffer.writerIndex()
        buffer.p1Alt2(0)
        buffer.p1Alt2(priority)
        buffer.p1Alt2((sizeX shl 4) or sizeZ)
        return flagWriteIndex
    }

    override fun rewriteExtendedInfoFlag(
        buffer: JagByteBuf,
        flagWriteIndex: Int,
        flag: Int,
    ) {
        val finalPosition = buffer.writerIndex()
        buffer.writerIndex(flagWriteIndex)
        buffer.p1Alt2(flag)
        buffer.writerIndex(finalPosition)
    }
}
