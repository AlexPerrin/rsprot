package net.rsprot.protocol.android.unverified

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
        // 242 add record (0x515cb0): [p1a3][ext flag p1][type p2a1][p1a2]; size/priority roles unverified.
        buffer.p1Alt3((sizeX shl 4) or sizeZ)
        val flagWriteIndex = buffer.writerIndex()
        buffer.p1(0)
        buffer.p2Alt1(id)
        buffer.p1Alt2(priority)
        return flagWriteIndex
    }

    override fun rewriteExtendedInfoFlag(
        buffer: JagByteBuf,
        flagWriteIndex: Int,
        flag: Int,
    ) {
        val finalPosition = buffer.writerIndex()
        buffer.writerIndex(flagWriteIndex)
        buffer.p1(flag)
        buffer.writerIndex(finalPosition)
    }
}
