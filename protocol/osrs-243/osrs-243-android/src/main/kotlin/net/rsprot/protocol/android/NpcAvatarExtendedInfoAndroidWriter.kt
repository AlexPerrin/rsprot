@file:Suppress("DuplicatedCode")

package net.rsprot.protocol.android

import io.netty.buffer.ByteBufAllocator
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.compression.provider.HuffmanCodecProvider
import net.rsprot.protocol.common.client.OldSchoolClientType
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Face
import net.rsprot.protocol.internal.game.outgoing.info.encoder.PrecomputedExtendedInfoEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcNameChangeEncoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.extendedinfo.NpcSayEncoder
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcAvatarExtendedInfo
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcAvatarExtendedInfoBlocks
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcAvatarExtendedInfoWriter
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.encoder.NpcExtendedInfoEncoders
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.BaseAnimationSet
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.BodyCustomisation
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.CombatLevelChange
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.HeadCustomisation
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.HeadIconCustomisation
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.NpcTinting
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.PlayerComposition
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.TypeCustomisation
import net.rsprot.protocol.internal.game.outgoing.info.npcinfo.extendedinfo.Transformation
import net.rsprot.protocol.internal.game.outgoing.info.playerinfo.extendedinfo.Appearance
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.ExactMove
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Freeze
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Sequence
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.SpotAnimList
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.Transparency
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
            AndroidNpcHeadIconCustomisationEncoder(),
            NpcNameChangeEncoder(),
            AndroidNpcHeadCustomisationEncoder(),
            AndroidNpcBodyCustomisationEncoder(),
            AndroidNpcTransformationEncoder(),
            AndroidNpcCombatLevelChangeEncoder(),
            AndroidNpcHitmarkEncoder(),
            AndroidNpcHeadbarEncoder(),
            AndroidNpcFaceEncoder(),
            AndroidNpcBaseAnimationSetEncoder(),
            AndroidNpcTransparencyEncoder(),
            AndroidNpcFreezeEncoder(),
        ),
    ) {
    override fun pExtendedInfo(
        buffer: JagByteBuf,
        localIndex: Int,
        observerIndex: Int,
        flag: Int,
        blocks: NpcAvatarExtendedInfoBlocks,
    ) {
        // Android NPC extended info (243.3 NPC_INFO reader, Ghidra 0x571864): flag bytes chain with
        // 0x1 (second byte), 0x800 (third) and 0x200000 (fourth). Blocks are written in the client's read order:
        // 0x2000 transparency, 0x1000 visible ops, 0x40 face, 0x80 transformation, 0x400000 head customisation,
        // 0x2000000 headbars, 0x40000 head icon customisation, 0x4000 exact move, 0x8000 body customisation,
        // 0x100000 hitmarks, 0x20000 base animation set, 0x2 spotanims, 0x20 freeze, 0x200 combat level change,
        // 0x8 say, 0x10 sequence, 0x100 tinting, 0x400 name change.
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
        if (flag and NpcAvatarExtendedInfo.TRANSPARENCY != 0) clientFlag = clientFlag or ANDROID_TRANSPARENCY
        if (flag and NpcAvatarExtendedInfo.HEAD_CUSTOMISATION != 0) clientFlag = clientFlag or ANDROID_HEAD_CUSTOMISATION
        if (flag and NpcAvatarExtendedInfo.HEADICON_CUSTOMISATION != 0) {
            clientFlag = clientFlag or ANDROID_HEADICON_CUSTOMISATION
        }
        if (flag and NpcAvatarExtendedInfo.BODY_CUSTOMISATION != 0) clientFlag = clientFlag or ANDROID_BODY_CUSTOMISATION
        if (flag and NpcAvatarExtendedInfo.BAS_CHANGE != 0) clientFlag = clientFlag or ANDROID_BAS_CHANGE
        if (flag and NpcAvatarExtendedInfo.FREEZE != 0) clientFlag = clientFlag or ANDROID_FREEZE
        if (flag and NpcAvatarExtendedInfo.LEVEL_CHANGE != 0) clientFlag = clientFlag or ANDROID_LEVEL_CHANGE
        if (flag and NpcAvatarExtendedInfo.NAME_CHANGE != 0) clientFlag = clientFlag or ANDROID_NAME_CHANGE
        if (clientFlag and 0xFFFFFF.inv() != 0) clientFlag = clientFlag or EXTENDED_LARGE
        if (clientFlag and 0xFFFF.inv() != 0) clientFlag = clientFlag or EXTENDED_MEDIUM
        if (clientFlag and 0xFF.inv() != 0) clientFlag = clientFlag or EXTENDED_SHORT
        buffer.p1(clientFlag)
        if (clientFlag and EXTENDED_SHORT != 0) buffer.p1(clientFlag shr 8)
        if (clientFlag and EXTENDED_MEDIUM != 0) buffer.p1(clientFlag shr 16)
        if (clientFlag and EXTENDED_LARGE != 0) buffer.p1(clientFlag shr 24)
        if (clientFlag and ANDROID_TRANSPARENCY != 0) pCachedData(buffer, blocks.transparency)
        if (clientFlag and ANDROID_OPS != 0) pCachedData(buffer, blocks.visibleOps)
        if (clientFlag and ANDROID_FACE != 0) pCachedData(buffer, blocks.face)
        if (clientFlag and ANDROID_TRANSFORMATION != 0) pCachedData(buffer, blocks.transformation)
        if (clientFlag and ANDROID_HEAD_CUSTOMISATION != 0) pCachedData(buffer, blocks.headCustomisation)
        if (clientFlag and ANDROID_HEADBARS != 0) pOnDemandData(buffer, localIndex, blocks.headbarList, observerIndex)
        if (clientFlag and ANDROID_HEADICON_CUSTOMISATION != 0) pCachedData(buffer, blocks.headIconCustomisation)
        if (clientFlag and ANDROID_EXACT_MOVE != 0) pCachedData(buffer, blocks.exactMove)
        if (clientFlag and ANDROID_BODY_CUSTOMISATION != 0) pCachedData(buffer, blocks.bodyCustomisation)
        if (clientFlag and ANDROID_HITMARKS != 0) pOnDemandData(buffer, localIndex, blocks.hitmarkList, observerIndex)
        if (clientFlag and ANDROID_BAS_CHANGE != 0) pCachedData(buffer, blocks.baseAnimationSet)
        if (clientFlag and ANDROID_SPOTANIM != 0) pCachedData(buffer, blocks.spotAnims)
        if (clientFlag and ANDROID_FREEZE != 0) pCachedData(buffer, blocks.freeze)
        if (clientFlag and ANDROID_LEVEL_CHANGE != 0) pCachedData(buffer, blocks.combatLevelChange)
        if (clientFlag and ANDROID_SAY != 0) pCachedData(buffer, blocks.say)
        if (clientFlag and ANDROID_SEQUENCE != 0) pCachedData(buffer, blocks.sequence)
        if (clientFlag and ANDROID_TINTING != 0) pCachedData(buffer, blocks.tinting)
        if (clientFlag and ANDROID_NAME_CHANGE != 0) pCachedData(buffer, blocks.nameChange)
    }

    private companion object {
        private const val ANDROID_SPOTANIM: Int = 0x2
        private const val ANDROID_SAY: Int = 0x8
        private const val ANDROID_SEQUENCE: Int = 0x10
        private const val ANDROID_FREEZE: Int = 0x20
        private const val ANDROID_FACE: Int = 0x40
        private const val ANDROID_TRANSFORMATION: Int = 0x80
        private const val ANDROID_TINTING: Int = 0x100
        private const val ANDROID_LEVEL_CHANGE: Int = 0x200
        private const val ANDROID_NAME_CHANGE: Int = 0x400
        private const val ANDROID_OPS: Int = 0x1000
        private const val ANDROID_TRANSPARENCY: Int = 0x2000
        private const val ANDROID_EXACT_MOVE: Int = 0x4000
        private const val ANDROID_BODY_CUSTOMISATION: Int = 0x8000
        private const val ANDROID_BAS_CHANGE: Int = 0x20000
        private const val ANDROID_HEADICON_CUSTOMISATION: Int = 0x40000
        private const val ANDROID_HITMARKS: Int = 0x100000
        private const val ANDROID_HEAD_CUSTOMISATION: Int = 0x400000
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

/** NPC flag 0x2000: [start LE lo+128][end LE][start transparency 128-b][end transparency 128-b][use start]. */
public class AndroidNpcTransparencyEncoder : PrecomputedExtendedInfoEncoder<Transparency> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Transparency,
    ): JagByteBuf {
        val buffer = alloc.buffer(7, 7).toJagByteBuf()
        buffer.p2Alt3(extendedInfo.start.toInt())
        buffer.p2Alt1(extendedInfo.end.toInt())
        buffer.p1Alt3(extendedInfo.startTransparency.toInt())
        buffer.p1Alt3(extendedInfo.endTransparency.toInt())
        buffer.p1(if (extendedInfo.useStartTransparency) 1 else 0)
        return buffer
    }
}

/**
 * NPC flag 0x400000: [flag], bit 0 reset; bit 1 [count b^0x80] models LE; bit 2 recolours LE and bit 3
 * retextures LE, as many as the NPC type has; bit 4 [mirror].
 */
public class AndroidNpcHeadCustomisationEncoder : PrecomputedExtendedInfoEncoder<HeadCustomisation> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: HeadCustomisation,
    ): JagByteBuf {
        val customisation =
            extendedInfo.customisation
                ?: return alloc.buffer(1, 1).toJagByteBuf().also { it.p1(FLAG_RESET) }
        val capacity =
            3 + (customisation.models.size * 4) +
                (customisation.recolours.size * 2) +
                (customisation.retexture.size * 2)
        val buffer = alloc.buffer(capacity, capacity).toJagByteBuf()
        var flag = 0
        if (customisation.models.isNotEmpty()) flag = flag or FLAG_REMODEL
        if (customisation.recolours.isNotEmpty()) flag = flag or FLAG_RECOLOUR
        if (customisation.retexture.isNotEmpty()) flag = flag or FLAG_RETEXTURE
        if (customisation.mirror != null) flag = flag or FLAG_MIRROR_LOCAL_PLAYER
        buffer.p1(flag)
        if (flag and FLAG_REMODEL != 0) {
            buffer.p1Alt1(customisation.models.size)
            for (model in customisation.models) {
                buffer.p4Alt1(model)
            }
        }
        if (flag and FLAG_RECOLOUR != 0) {
            for (recol in customisation.recolours) {
                buffer.p2Alt1(recol)
            }
        }
        if (flag and FLAG_RETEXTURE != 0) {
            for (retex in customisation.retexture) {
                buffer.p2Alt1(retex)
            }
        }
        if (flag and FLAG_MIRROR_LOCAL_PLAYER != 0) {
            buffer.p1(if (customisation.mirror == true) 1 else 0)
        }
        return buffer
    }

    private companion object {
        private const val FLAG_RESET: Int = 0x1
        private const val FLAG_REMODEL: Int = 0x2
        private const val FLAG_RECOLOUR: Int = 0x4
        private const val FLAG_RETEXTURE: Int = 0x8
        private const val FLAG_MIRROR_LOCAL_PLAYER: Int = 0x10
    }
}

/** NPC flag 0x40000: [flag 128-b], per set bit of 8 [group smart 2or4 null][index smart 1or2 null]. */
public class AndroidNpcHeadIconCustomisationEncoder : PrecomputedExtendedInfoEncoder<HeadIconCustomisation> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: HeadIconCustomisation,
    ): JagByteBuf {
        val capacity = 1 + 8 * 6
        val buffer = alloc.buffer(capacity, capacity).toJagByteBuf()
        val flag = extendedInfo.flag
        buffer.p1Alt3(flag)
        for (i in extendedInfo.headIconGroups.indices) {
            if (flag and (1 shl i) == 0) {
                continue
            }
            buffer.pSmart2or4null(extendedInfo.headIconGroups[i])
            buffer.pSmart1or2null(extendedInfo.headIconIndices[i].toInt())
        }
        return buffer
    }
}

/**
 * NPC flag 0x8000: [flag 128-b], bit 0 reset; bit 1 [count 128-b] models (p4Alt3); bit 2 [recolour-all b^0x80]
 * [value LE] then, unless a whole-model recolour, [count -b] recolours LE; bit 3 [count b^0x80] retextures BE;
 * bit 4 mirror (no data); bit 5 the player composition's [body type 128-b][count 128-b] ident kits BE lo+128.
 */
public class AndroidNpcBodyCustomisationEncoder : PrecomputedExtendedInfoEncoder<BodyCustomisation> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: BodyCustomisation,
    ): JagByteBuf {
        val customisation = extendedInfo.customisation
        if (customisation != null) {
            return precomputeCustomisation(alloc, customisation)
        }
        val composition = extendedInfo.composition
        if (composition != null) {
            return precomputeComposition(alloc, composition)
        }
        return alloc.buffer(1, 1).toJagByteBuf().also { it.p1Alt3(FLAG_RESET) }
    }

    private fun precomputeCustomisation(
        alloc: ByteBufAllocator,
        customisation: TypeCustomisation,
    ): JagByteBuf {
        val capacity =
            9 + (customisation.models.size * 4) +
                (customisation.recolours.size * 2) +
                (customisation.retexture.size * 2)
        val buffer = alloc.buffer(capacity, capacity).toJagByteBuf()
        var flag = 0
        if (customisation.models.isNotEmpty()) flag = flag or FLAG_REMODEL
        if (customisation.recolours.isNotEmpty() || customisation.recolAll != null) flag = flag or FLAG_RECOLOUR
        if (customisation.retexture.isNotEmpty()) flag = flag or FLAG_RETEXTURE
        if (customisation.mirror == true) flag = flag or FLAG_MIRROR_LOCAL_PLAYER
        buffer.p1Alt3(flag)
        if (flag and FLAG_REMODEL != 0) {
            buffer.p1Alt3(customisation.models.size)
            for (model in customisation.models) {
                buffer.p4Alt3(model)
            }
        }
        if (flag and FLAG_RECOLOUR != 0) {
            val recolAll = customisation.recolAll
            buffer.p1Alt1(if (recolAll != null) 1 else 0)
            if (recolAll != null) {
                buffer.p2Alt1(recolAll)
            }
            if (recolAll == null || recolAll == 65535) {
                buffer.p1Alt2(customisation.recolours.size)
                for (recol in customisation.recolours) {
                    buffer.p2Alt1(recol)
                }
            }
        }
        if (flag and FLAG_RETEXTURE != 0) {
            buffer.p1Alt1(customisation.retexture.size)
            for (retex in customisation.retexture) {
                buffer.p2(retex)
            }
        }
        return buffer
    }

    private fun precomputeComposition(
        alloc: ByteBufAllocator,
        composition: PlayerComposition,
    ): JagByteBuf {
        val colours = composition.colours
        val capacity = 6 + (12 * (4 + 2)) + ((colours?.size ?: 0) * 2)
        val buffer = alloc.buffer(capacity, capacity).toJagByteBuf()
        var flag = FLAG_REMODEL or FLAG_PLAYER_COMPOSITION
        if (colours != null) flag = flag or FLAG_RECOLOUR
        buffer.p1Alt3(flag)
        buffer.p1Alt3(12)
        val identKit = composition.identKit
        val objs = composition.wornObjs
        val hiddenWearposFlag = hiddenWearposFlag(composition.hiddenWearPos)
        for (wearpos in 0..<12) {
            val obj = objs[wearpos].toInt() and 0xFFFF
            val model =
                when {
                    hiddenWearposFlag and (1 shl wearpos) != 0 -> 0
                    obj != 0xFFFF -> obj + 0x800
                    else -> identKitModel(identKit, wearpos)
                }
            buffer.p4Alt3(model)
        }
        if (colours != null) {
            buffer.p1Alt1(0)
            buffer.p1Alt2(colours.size)
            for (recol in colours) {
                buffer.p2Alt1(recol.toInt() and 0xFFFF)
            }
        }
        buffer.p1Alt3(composition.bodyType.toInt())
        buffer.p1Alt3(12)
        for (wearpos in 0..<12) {
            buffer.p2Alt2(identKitModel(identKit, wearpos))
        }
        return buffer
    }

    private fun identKitModel(
        identKit: ShortArray,
        wearpos: Int,
    ): Int {
        val identKitSlot = Appearance.identKitSlotList[wearpos]
        if (identKitSlot == -1) {
            return 0
        }
        val identKitValue = identKit[identKitSlot].toInt() and 0xFFFF
        return if (identKitValue == 0xFFFF) 0 else identKitValue + 0x100
    }

    private fun hiddenWearposFlag(hidden: ByteArray): Int {
        var flag = 0
        for (i in 0..<12) {
            val pos = hidden[i].toInt()
            val wearpos2 = pos and 0xF
            if (wearpos2 != 0xF) {
                flag = flag or (1 shl wearpos2)
            }
            val wearpos3 = pos ushr 4 and 0xF
            if (wearpos3 != 0xF) {
                flag = flag or (1 shl wearpos3)
            }
        }
        return flag
    }

    private companion object {
        private const val FLAG_RESET: Int = 0x1
        private const val FLAG_REMODEL: Int = 0x2
        private const val FLAG_RECOLOUR: Int = 0x4
        private const val FLAG_RETEXTURE: Int = 0x8
        private const val FLAG_MIRROR_LOCAL_PLAYER: Int = 0x10
        private const val FLAG_PLAYER_COMPOSITION: Int = 0x20
    }
}

/** NPC flag 0x20000: [overrides LE], then per set bit 0-14 its animation in that bit's transform. */
public class AndroidNpcBaseAnimationSetEncoder : PrecomputedExtendedInfoEncoder<BaseAnimationSet> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: BaseAnimationSet,
    ): JagByteBuf {
        val flag = extendedInfo.overrides
        val capacity = 4 + (flag.countOneBits() * 2)
        val buffer = alloc.buffer(capacity, capacity).toJagByteBuf()
        buffer.p4Alt1(flag)
        buffer.pAnimations(flag, extendedInfo)
        return buffer
    }

    private fun JagByteBuf.pAnimations(
        flag: Int,
        set: BaseAnimationSet,
    ) {
        if (flag and 0x1 != 0) p2(set.turnLeftAnim.toInt())
        if (flag and 0x2 != 0) p2Alt1(set.turnRightAnim.toInt())
        if (flag and 0x4 != 0) p2Alt3(set.walkAnim.toInt())
        if (flag and 0x8 != 0) p2Alt3(set.walkAnimBack.toInt())
        if (flag and 0x10 != 0) p2Alt3(set.walkAnimLeft.toInt())
        if (flag and 0x20 != 0) p2Alt2(set.walkAnimRight.toInt())
        if (flag and 0x40 != 0) p2Alt2(set.runAnim.toInt())
        if (flag and 0x80 != 0) p2Alt1(set.runAnimBack.toInt())
        if (flag and 0x100 != 0) p2Alt3(set.runAnimLeft.toInt())
        if (flag and 0x200 != 0) p2Alt1(set.runAnimRight.toInt())
        if (flag and 0x400 != 0) p2(set.crawlAnim.toInt())
        if (flag and 0x800 != 0) p2Alt2(set.crawlAnimBack.toInt())
        if (flag and 0x1000 != 0) p2(set.crawlAnimLeft.toInt())
        if (flag and 0x2000 != 0) p2Alt1(set.crawlAnimRight.toInt())
        if (flag and 0x4000 != 0) p2(set.readyAnim.toInt())
    }
}

/** NPC flag 0x20: [delay BE lo+128][duration BE][cancel sequence]. */
public class AndroidNpcFreezeEncoder : PrecomputedExtendedInfoEncoder<Freeze> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: Freeze,
    ): JagByteBuf {
        val buffer = alloc.buffer(5, 5).toJagByteBuf()
        buffer.p2Alt2(extendedInfo.delay.toInt())
        buffer.p2(extendedInfo.duration.toInt())
        buffer.p1(if (extendedInfo.cancelSequence) 1 else 0)
        return buffer
    }
}

/** NPC flag 0x200: [level BE]. */
public class AndroidNpcCombatLevelChangeEncoder : PrecomputedExtendedInfoEncoder<CombatLevelChange> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: CombatLevelChange,
    ): JagByteBuf = alloc.buffer(4, 4).toJagByteBuf().also { it.p4(extendedInfo.level) }
}
