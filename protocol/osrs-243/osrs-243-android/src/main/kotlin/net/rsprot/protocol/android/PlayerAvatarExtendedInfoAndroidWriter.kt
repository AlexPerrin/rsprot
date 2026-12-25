package net.rsprot.protocol.android

import io.netty.buffer.ByteBufAllocator
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.compression.provider.HuffmanCodecProvider
import net.rsprot.protocol.common.client.OldSchoolClientType
import net.rsprot.protocol.game.outgoing.codec.playerinfo.extendedinfo.PlayerResetEncoder
import net.rsprot.protocol.game.outgoing.codec.playerinfo.extendedinfo.PlayerSayEncoder
import net.rsprot.protocol.game.outgoing.info.playerinfo.PlayerAvatarExtendedInfo
import net.rsprot.protocol.game.outgoing.info.playerinfo.PlayerAvatarExtendedInfoBlocks
import net.rsprot.protocol.game.outgoing.info.playerinfo.PlayerAvatarExtendedInfoWriter
import net.rsprot.protocol.internal.game.outgoing.info.encoder.OnDemandExtendedInfoEncoder
import net.rsprot.protocol.internal.game.outgoing.info.encoder.PrecomputedExtendedInfoEncoder
import net.rsprot.protocol.internal.game.outgoing.info.playerinfo.encoder.PlayerExtendedInfoEncoders
import net.rsprot.protocol.internal.game.outgoing.info.playerinfo.extendedinfo.MoveSpeed
import net.rsprot.protocol.internal.game.outgoing.info.playerinfo.extendedinfo.PlayerTintingList
import net.rsprot.protocol.internal.game.outgoing.info.playerinfo.extendedinfo.TemporaryMoveSpeed
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Sequence
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.ExactMove
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Face
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Freeze
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Transparency
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.SpotAnimList
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.util.SpotAnim
import net.rsprot.protocol.internal.game.outgoing.info.playerinfo.extendedinfo.Chat

/**
 * Player extended info for the Android client, from the 243.3 PLAYER_INFO_V2 reader (Ghidra 0x5b5dc0).
 *
 * Flags are 1-3 raw bytes: 0x1 in the first byte announces a second, 0x2000 a third. Blocks follow
 * in the order the client tests them:
 *   0x8 reset, 0x200 ?, 0x800 temp move speed, 0x4 appearance, 0x2 face, 0x1000 tinting, 0x400 chat,
 *   0x8000 move speed, 0x40000 freeze, 0x10000 headbars, 0x80 sequence, 0x20000 hitmarks, 0x80000 transparency,
 *   0x10 spotanims, 0x40 ?, 0x20 say, 0x100000 ?, 0x4000 exact move
 *
 * Only blocks whose Android layout has been verified are written; any other flagged block is
 * dropped from the update rather than sent in a layout the client would misread.
 */
public class PlayerAvatarExtendedInfoAndroidWriter :
    PlayerAvatarExtendedInfoWriter(
        OldSchoolClientType.ANDROID,
        PlayerExtendedInfoEncoders(
            OldSchoolClientType.ANDROID,
            AndroidPlayerAppearanceEncoder(),
            AndroidPlayerChatEncoder(),
            AndroidPlayerExactMoveEncoder(),
            AndroidPlayerFacingEncoder(),
            AndroidPlayerHitEncoder(),
            AndroidPlayerHeadbarEncoder(),
            AndroidPlayerMoveSpeedEncoder(),
            PlayerSayEncoder(),
            AndroidPlayerSequenceEncoder(),
            AndroidPlayerSpotAnimEncoder(),
            AndroidPlayerTemporaryMoveSpeedEncoder(),
            AndroidPlayerTintingEncoder(),
            AndroidPlayerTransparencyEncoder(),
            AndroidPlayerFreezeEncoder(),
            PlayerResetEncoder(),
        ),
    ) {
    override fun pExtendedInfo(
        buffer: JagByteBuf,
        localIndex: Int,
        observerIndex: Int,
        flag: Int,
        blocks: PlayerAvatarExtendedInfoBlocks,
    ) {
        var clientFlag = 0
        if (flag and PlayerAvatarExtendedInfo.SEQUENCE != 0) clientFlag = clientFlag or SEQUENCE
        if (flag and PlayerAvatarExtendedInfo.MOVE_SPEED != 0) clientFlag = clientFlag or MOVE_SPEED
        if (flag and PlayerAvatarExtendedInfo.FACE != 0) clientFlag = clientFlag or FACE
        if (flag and PlayerAvatarExtendedInfo.TEMP_MOVE_SPEED != 0) clientFlag = clientFlag or TEMP_MOVE_SPEED
        if (flag and PlayerAvatarExtendedInfo.CHAT != 0) clientFlag = clientFlag or CHAT
        if (flag and PlayerAvatarExtendedInfo.APPEARANCE != 0) clientFlag = clientFlag or APPEARANCE
        if (flag and PlayerAvatarExtendedInfo.HEADBARS != 0) clientFlag = clientFlag or HEADBARS
        if (flag and PlayerAvatarExtendedInfo.HITMARKS != 0) clientFlag = clientFlag or HITMARKS
        if (flag and PlayerAvatarExtendedInfo.TINTING != 0) clientFlag = clientFlag or TINTING
        if (flag and PlayerAvatarExtendedInfo.SPOTANIM != 0) clientFlag = clientFlag or SPOTANIM
        if (flag and PlayerAvatarExtendedInfo.SAY != 0) clientFlag = clientFlag or SAY
        if (flag and PlayerAvatarExtendedInfo.EXACT_MOVE != 0) clientFlag = clientFlag or EXACT_MOVE
        if (flag and PlayerAvatarExtendedInfo.FREEZE != 0) clientFlag = clientFlag or FREEZE
        if (flag and PlayerAvatarExtendedInfo.TRANSPARENCY != 0) clientFlag = clientFlag or TRANSPARENCY
        if (clientFlag and 0xFF.inv() != 0) clientFlag = clientFlag or EXTENDED_SHORT
        if (clientFlag and 0xFFFF.inv() != 0) clientFlag = clientFlag or EXTENDED_MEDIUM

        buffer.p1(clientFlag)
        if (clientFlag and EXTENDED_SHORT != 0) buffer.p1(clientFlag shr 8)
        if (clientFlag and EXTENDED_MEDIUM != 0) buffer.p1(clientFlag shr 16)

        if (clientFlag and TEMP_MOVE_SPEED != 0) pCachedData(buffer, blocks.temporaryMoveSpeed)
        if (clientFlag and APPEARANCE != 0) pCachedData(buffer, blocks.appearance)
        if (clientFlag and FACE != 0) pCachedData(buffer, blocks.face)
        if (clientFlag and TINTING != 0) pOnDemandData(buffer, localIndex, blocks.tinting, observerIndex)
        if (clientFlag and CHAT != 0) pCachedData(buffer, blocks.chat)
        if (clientFlag and MOVE_SPEED != 0) pCachedData(buffer, blocks.moveSpeed)
        if (clientFlag and FREEZE != 0) pCachedData(buffer, blocks.freeze)
        if (clientFlag and HEADBARS != 0) pOnDemandData(buffer, localIndex, blocks.headbarList, observerIndex)
        if (clientFlag and SEQUENCE != 0) pCachedData(buffer, blocks.sequence)
        if (clientFlag and HITMARKS != 0) pOnDemandData(buffer, localIndex, blocks.hitmarkList, observerIndex)
        if (clientFlag and TRANSPARENCY != 0) pCachedData(buffer, blocks.transparency)
        if (clientFlag and SPOTANIM != 0) pCachedData(buffer, blocks.spotAnims)
        if (clientFlag and SAY != 0) pCachedData(buffer, blocks.say)
        if (clientFlag and EXACT_MOVE != 0) pCachedData(buffer, blocks.exactMove)
    }

    private companion object {
        private const val EXTENDED_SHORT = 0x1
        private const val EXTENDED_MEDIUM = 0x2000

        private const val FACE = 0x2
        private const val APPEARANCE = 0x4
        private const val SPOTANIM = 0x10
        private const val SAY = 0x20
        private const val SEQUENCE = 0x80
        private const val CHAT = 0x400
        private const val TEMP_MOVE_SPEED = 0x800
        private const val TINTING = 0x1000
        private const val EXACT_MOVE = 0x4000
        private const val MOVE_SPEED = 0x8000
        private const val HEADBARS = 0x10000
        private const val HITMARKS = 0x20000
        private const val FREEZE = 0x40000
        private const val TRANSPARENCY = 0x80000
    }
}

/** Flag 0x8000: one byte, read as 128-b. */
public class AndroidPlayerMoveSpeedEncoder : PrecomputedExtendedInfoEncoder<MoveSpeed> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: MoveSpeed,
    ): JagByteBuf = alloc.buffer(1, 1).toJagByteBuf().also { it.p1Alt3(extendedInfo.value) }
}

/** Flag 0x800: one byte, read as b^0x80 (127 = teleport). */
public class AndroidPlayerTemporaryMoveSpeedEncoder : PrecomputedExtendedInfoEncoder<TemporaryMoveSpeed> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: TemporaryMoveSpeed,
    ): JagByteBuf = alloc.buffer(1, 1).toJagByteBuf().also { it.p1Alt1(extendedInfo.value) }
}

/** Flag 0x80: [id BE lo+128][delay b^0x80]. */
public class AndroidPlayerSequenceEncoder : PrecomputedExtendedInfoEncoder<Sequence> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Sequence,
    ): JagByteBuf =
        alloc.buffer(3, 3).toJagByteBuf().also {
            it.p2Alt2(extendedInfo.id.toInt())
            it.p1Alt1(extendedInfo.delay.toInt())
        }
}

/**
 * Flag 0x400: [colour << 8 | effects BE lo+128][modicon b^0x80][autotyper b^0x80][huffman length -b]
 * [huffman bytes raw][pattern bytes 128-b].
 */
public class AndroidPlayerChatEncoder : PrecomputedExtendedInfoEncoder<Chat> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Chat,
    ): JagByteBuf {
        val text = extendedInfo.text ?: ""
        val colour = extendedInfo.colour.toInt()
        val patternLength = if (colour in 13..20) colour - 12 else 0
        val buffer = alloc.buffer(5 + text.length + patternLength).toJagByteBuf()
        buffer.p2Alt2(colour shl 8 or extendedInfo.effects.toInt())
        buffer.p1Alt1(extendedInfo.modicon.toInt())
        buffer.p1Alt1(if (extendedInfo.autotyper) 1 else 0)
        val huffmanBuffer = alloc.buffer(text.length).toJagByteBuf()
        try {
            huffmanCodecProvider.provide().encode(huffmanBuffer, text)
            buffer.p1Alt2(huffmanBuffer.readableBytes())
            buffer.pdata(huffmanBuffer.buffer)
        } finally {
            huffmanBuffer.buffer.release()
        }
        if (patternLength in 1..8) {
            val pattern = checkNotNull(extendedInfo.pattern)
            for (i in 0..<patternLength) {
                buffer.p1Alt3(pattern[i].toInt())
            }
        }
        return buffer
    }
}

/** Flag 0x2: [flag -b] then the desktop face payload. */
public class AndroidPlayerFacingEncoder : PrecomputedExtendedInfoEncoder<Face> {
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

/** Flag 0x1000: [start LE][end BE lo+128][hue -b][saturation][lightness 128-b][weight b^0x80]. */
public class AndroidPlayerTintingEncoder : OnDemandExtendedInfoEncoder<PlayerTintingList> {
    override fun encode(
        buffer: JagByteBuf,
        localPlayerIndex: Int,
        updatedAvatarIndex: Int,
        extendedInfo: PlayerTintingList,
    ) {
        val tinting = extendedInfo[localPlayerIndex]
        buffer.p2Alt1(tinting.start.toInt())
        buffer.p2Alt2(tinting.end.toInt())
        buffer.p1Alt2(tinting.hue.toInt())
        buffer.p1(tinting.saturation.toInt())
        buffer.p1Alt3(tinting.lightness.toInt())
        buffer.p1Alt1(tinting.weight.toInt())
    }
}

/** Flag 0x10: [count b^0x80], per entry [slot -b][id LE lo+128][height << 16 | delay LE][loop -b]. */
public class AndroidPlayerSpotAnimEncoder : PrecomputedExtendedInfoEncoder<SpotAnimList> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: SpotAnimList,
    ): JagByteBuf {
        val changelist = extendedInfo.changelist
        val count = changelist.cardinality()
        val capacity = 1 + count * 8
        val buffer = alloc.buffer(capacity, capacity).toJagByteBuf()
        buffer.p1Alt1(count)
        val spotanims = extendedInfo.spotanims
        var slot = changelist.nextSetBit(0)
        while (slot != -1) {
            val spotanim = SpotAnim(spotanims[slot])
            buffer.p1Alt2(slot)
            buffer.p2Alt3(spotanim.id)
            buffer.p4Alt1(spotanim.delay or (spotanim.height shl 16))
            buffer.p1Alt2(if (spotanim.loop) 1 else 0)
            slot = changelist.nextSetBit(slot + 1)
        }
        return buffer
    }
}

/** Flag 0x4000: [dx1 -b][dz1 -b][dx2][dz2 128-b][delay1 LE][delay2 BE lo+128][direction LE]. */
public class AndroidPlayerExactMoveEncoder : PrecomputedExtendedInfoEncoder<ExactMove> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: ExactMove,
    ): JagByteBuf {
        val buffer = alloc.buffer(10, 10).toJagByteBuf()
        buffer.p1Alt2(extendedInfo.deltaX1.toInt())
        buffer.p1Alt2(extendedInfo.deltaZ1.toInt())
        buffer.p1(extendedInfo.deltaX2.toInt())
        buffer.p1Alt3(extendedInfo.deltaZ2.toInt())
        buffer.p2Alt1(extendedInfo.delay1.toInt())
        buffer.p2Alt2(extendedInfo.delay2.toInt())
        buffer.p2Alt1(extendedInfo.direction.toInt())
        return buffer
    }
}

/** Flag 0x40000: [delay BE][duration LE lo+128][cancel sequence b^0x80]. */
public class AndroidPlayerFreezeEncoder : PrecomputedExtendedInfoEncoder<Freeze> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Freeze,
    ): JagByteBuf {
        val buffer = alloc.buffer(5, 5).toJagByteBuf()
        buffer.p2(extendedInfo.delay.toInt())
        buffer.p2Alt3(extendedInfo.duration.toInt())
        buffer.p1Alt1(if (extendedInfo.cancelSequence) 1 else 0)
        return buffer
    }
}

/** Flag 0x80000: [start BE lo+128][end LE lo+128][start transparency][end transparency][use start]. */
public class AndroidPlayerTransparencyEncoder : PrecomputedExtendedInfoEncoder<Transparency> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Transparency,
    ): JagByteBuf {
        val buffer = alloc.buffer(7, 7).toJagByteBuf()
        buffer.p2Alt2(extendedInfo.start.toInt())
        buffer.p2Alt3(extendedInfo.end.toInt())
        buffer.p1(extendedInfo.startTransparency.toInt())
        buffer.p1(extendedInfo.endTransparency.toInt())
        buffer.p1(if (extendedInfo.useStartTransparency) 1 else 0)
        return buffer
    }
}
