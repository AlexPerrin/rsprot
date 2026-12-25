@file:Suppress("DuplicatedCode")

package net.rsprot.protocol.android

import io.netty.buffer.ByteBufAllocator
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.compression.provider.HuffmanCodecProvider
import net.rsprot.protocol.common.client.OldSchoolClientType
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcBaseAnimationSetEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcBodyCustomisationEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcCombatLevelChangeEncoder
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Face
import net.rsprot.protocol.internal.game.outgoing.info.encoder.PrecomputedExtendedInfoEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcFreezeEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcHeadCustomisationEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcHeadIconCustomisationEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcNameChangeEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcSayEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcTransparencyEncoder
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcAvatarExtendedInfo
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcAvatarExtendedInfoBlocks
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcAvatarExtendedInfoWriter
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.encoder.NpcExtendedInfoEncoders
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.NpcTinting
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.Transformation
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.ExactMove
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Sequence
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.SpotAnimList
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.VisibleOps
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.util.SpotAnim

@Suppress("DuplicatedCode")
public class NpcAvatarExtendedInfoAndroidWriter :
    NpcAvatarExtendedInfoWriter(
        OldSchoolClientType.ANDROID,
        NpcExtendedInfoEncoders(
            OldSchoolClientType.ANDROID,
            AndroidNpcSpotAnimEncoder(),
            NpcSayEncoder(),
            AndroidNpcVisibleOpsEncoder(),
            AndroidNpcExactMoveEncoder(),
            AndroidNpcSequenceEncoder(),
            AndroidNpcTintingEncoder(),
            NpcHeadIconCustomisationEncoder(),
            NpcNameChangeEncoder(),
            NpcHeadCustomisationEncoder(),
            NpcBodyCustomisationEncoder(),
            AndroidNpcTransformationEncoder(),
            NpcCombatLevelChangeEncoder(),
            AndroidNpcHitmarkEncoder(),
            AndroidNpcHeadbarEncoder(),
            AndroidNpcFaceEncoder(),
            NpcBaseAnimationSetEncoder(),
            NpcTransparencyEncoder(),
            NpcFreezeEncoder(),
        ),
    ) {
    override fun pExtendedInfo(
        buffer: JagByteBuf,
        localIndex: Int,
        observerIndex: Int,
        flag: Int,
        blocks: NpcAvatarExtendedInfoBlocks,
    ) {
        // Android NPC extended info (243.2 NPC_INFO reader, Ghidra 0x5717f8): flag bytes chain with
        // 0x1 (second byte), 0x800 (third) and 0x200000 (fourth). Only blocks with a verified
        // Android layout are written, in the client's read order: 0x1000 visible ops, 0x40 face,
        // 0x80 transformation, 0x2000000 headbars, 0x4000 exact move, 0x100000 hitmarks, 0x2 spotanims, 0x8 say,
        // 0x10 sequence, 0x100 tinting. Anything else is dropped.
        var clientFlag = 0
        if (flag and NpcAvatarExtendedInfo.TRANSFORMATION != 0) clientFlag = clientFlag or ANDROID_TRANSFORMATION
        if (flag and NpcAvatarExtendedInfo.SEQUENCE != 0) clientFlag = clientFlag or ANDROID_SEQUENCE
        if (flag and NpcAvatarExtendedInfo.SAY != 0) clientFlag = clientFlag or ANDROID_SAY
        if (flag and NpcAvatarExtendedInfo.HEADBARS != 0) clientFlag = clientFlag or ANDROID_HEADBARS
        if (flag and NpcAvatarExtendedInfo.HITMARKS != 0) clientFlag = clientFlag or ANDROID_HITMARKS
        if (flag and NpcAvatarExtendedInfo.FACE != 0) clientFlag = clientFlag or ANDROID_FACE
        if (flag and NpcAvatarExtendedInfo.OPS != 0) clientFlag = clientFlag or ANDROID_OPS
        if (flag and NpcAvatarExtendedInfo.EXACT_MOVE != 0) clientFlag = clientFlag or ANDROID_EXACT_MOVE
        if (flag and NpcAvatarExtendedInfo.SPOTANIM != 0) clientFlag = clientFlag or ANDROID_SPOTANIM
        if (flag and NpcAvatarExtendedInfo.TINTING != 0) clientFlag = clientFlag or ANDROID_TINTING
        if (clientFlag and 0xFFFFFF.inv() != 0) clientFlag = clientFlag or EXTENDED_LARGE
        if (clientFlag and 0xFFFF.inv() != 0) clientFlag = clientFlag or EXTENDED_MEDIUM
        if (clientFlag and 0xFF.inv() != 0) clientFlag = clientFlag or EXTENDED_SHORT
        buffer.p1(clientFlag)
        if (clientFlag and EXTENDED_SHORT != 0) buffer.p1(clientFlag shr 8)
        if (clientFlag and EXTENDED_MEDIUM != 0) buffer.p1(clientFlag shr 16)
        if (clientFlag and EXTENDED_LARGE != 0) buffer.p1(clientFlag shr 24)
        if (clientFlag and ANDROID_OPS != 0) pCachedData(buffer, blocks.visibleOps)
        if (clientFlag and ANDROID_FACE != 0) pCachedData(buffer, blocks.face)
        if (clientFlag and ANDROID_TRANSFORMATION != 0) pCachedData(buffer, blocks.transformation)
        if (clientFlag and ANDROID_HEADBARS != 0) pOnDemandData(buffer, localIndex, blocks.headbarList, observerIndex)
        if (clientFlag and ANDROID_EXACT_MOVE != 0) pCachedData(buffer, blocks.exactMove)
        if (clientFlag and ANDROID_HITMARKS != 0) pOnDemandData(buffer, localIndex, blocks.hitmarkList, observerIndex)
        if (clientFlag and ANDROID_SPOTANIM != 0) pCachedData(buffer, blocks.spotAnims)
        if (clientFlag and ANDROID_SAY != 0) pCachedData(buffer, blocks.say)
        if (clientFlag and ANDROID_SEQUENCE != 0) pCachedData(buffer, blocks.sequence)
        if (clientFlag and ANDROID_TINTING != 0) pCachedData(buffer, blocks.tinting)
    }

    private companion object {
        private const val ANDROID_SPOTANIM: Int = 0x2
        private const val ANDROID_SAY: Int = 0x8
        private const val ANDROID_SEQUENCE: Int = 0x10
        private const val ANDROID_FACE: Int = 0x40
        private const val ANDROID_TRANSFORMATION: Int = 0x80
        private const val ANDROID_TINTING: Int = 0x100
        private const val ANDROID_OPS: Int = 0x1000
        private const val ANDROID_EXACT_MOVE: Int = 0x4000
        private const val ANDROID_HITMARKS: Int = 0x100000
        private const val ANDROID_HEADBARS: Int = 0x2000000
        private const val EXTENDED_SHORT: Int = 0x1
        private const val EXTENDED_MEDIUM: Int = 0x800
        private const val EXTENDED_LARGE: Int = 0x200000
    }
}

/** NPC flag 0x80: [id LE]. */
public class AndroidNpcTransformationEncoder : PrecomputedExtendedInfoEncoder<Transformation> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Transformation,
    ): JagByteBuf = alloc.buffer(2, 2).toJagByteBuf().also { it.p2Alt1(extendedInfo.id.toInt()) }
}

/** NPC flag 0x10: [id BE lo+128][delay -b]. */
public class AndroidNpcSequenceEncoder : PrecomputedExtendedInfoEncoder<Sequence> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Sequence,
    ): JagByteBuf =
        alloc.buffer(3, 3).toJagByteBuf().also {
            it.p2Alt2(extendedInfo.id.toInt())
            it.p1Alt2(extendedInfo.delay.toInt())
        }
}

/**
 * NPC flag 0x40: the face flag byte as -b, then the shared face payload (same as desktop).
 */
public class AndroidNpcFaceEncoder : PrecomputedExtendedInfoEncoder<Face> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Face,
    ): JagByteBuf {
        val buffer = alloc.buffer(9, 9).toJagByteBuf()
        var flag = extendedInfo.walkMode or (extendedInfo.kind.value shl 3)
        if (extendedInfo.instant) flag = flag or (1 shl 6)
        buffer.p1Alt2(flag)
        extendedInfo.encode(buffer)
        return buffer
    }
}

/** NPC flag 0x1000: [ops 128-b], stored as the NPC's op mask (bit i = op i+1 shown). */
public class AndroidNpcVisibleOpsEncoder : PrecomputedExtendedInfoEncoder<VisibleOps> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: VisibleOps,
    ): JagByteBuf = alloc.buffer(1, 1).toJagByteBuf().also { it.p1Alt3(extendedInfo.ops.toInt()) }
}

/** NPC flag 0x2: [count -b], per entry [slot][id LE lo+128][height << 16 | delay LE][loop]. */
public class AndroidNpcSpotAnimEncoder : PrecomputedExtendedInfoEncoder<SpotAnimList> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: SpotAnimList,
    ): JagByteBuf {
        val changelist = extendedInfo.changelist
        val count = changelist.cardinality()
        val capacity = 1 + count * 8
        val buffer = alloc.buffer(capacity, capacity).toJagByteBuf()
        buffer.p1Alt2(count)
        val spotanims = extendedInfo.spotanims
        var slot = changelist.nextSetBit(0)
        while (slot != -1) {
            val spotanim = SpotAnim(spotanims[slot])
            buffer.p1(slot)
            buffer.p2Alt3(spotanim.id)
            buffer.p4Alt1(spotanim.delay or (spotanim.height shl 16))
            buffer.p1(if (spotanim.loop) 1 else 0)
            slot = changelist.nextSetBit(slot + 1)
        }
        return buffer
    }
}

/** NPC flag 0x4000: [dx1 -b][dz1][dx2 -b][dz2][delay1 BE lo+128][delay2 LE lo+128][direction BE]. */
public class AndroidNpcExactMoveEncoder : PrecomputedExtendedInfoEncoder<ExactMove> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: ExactMove,
    ): JagByteBuf {
        val buffer = alloc.buffer(10, 10).toJagByteBuf()
        buffer.p1Alt2(extendedInfo.deltaX1.toInt())
        buffer.p1(extendedInfo.deltaZ1.toInt())
        buffer.p1Alt2(extendedInfo.deltaX2.toInt())
        buffer.p1(extendedInfo.deltaZ2.toInt())
        buffer.p2Alt2(extendedInfo.delay1.toInt())
        buffer.p2Alt3(extendedInfo.delay2.toInt())
        buffer.p2(extendedInfo.direction.toInt())
        return buffer
    }
}

/** NPC flag 0x100: [start LE][end LE][hue 128-b][saturation 128-b][lightness b^0x80][weight 128-b]. */
public class AndroidNpcTintingEncoder : PrecomputedExtendedInfoEncoder<NpcTinting> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: NpcTinting,
    ): JagByteBuf {
        val buffer = alloc.buffer(10, 10).toJagByteBuf()
        val tinting = extendedInfo.global
        buffer.p2Alt1(tinting.start.toInt())
        buffer.p2Alt1(tinting.end.toInt())
        buffer.p1Alt3(tinting.hue.toInt())
        buffer.p1Alt3(tinting.saturation.toInt())
        buffer.p1Alt1(tinting.lightness.toInt())
        buffer.p1Alt3(tinting.weight.toInt())
        return buffer
    }
}
