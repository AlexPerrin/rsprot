@file:Suppress("DuplicatedCode")

package net.rsprot.protocol.android.unverified

import net.rsprot.protocol.game.outgoing.codec.worldentity.extendedinfo.WorldEntitySequenceEncoder
import com.github.michaelbull.logging.InlineLogger
import io.netty.buffer.ByteBufAllocator
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.compression.provider.HuffmanCodecProvider
import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.common.client.OldSchoolClientType
import net.rsprot.protocol.game.outgoing.info.worldentityinfo.WorldEntityAvatarExtendedInfo
import net.rsprot.protocol.game.outgoing.info.worldentityinfo.WorldEntityAvatarExtendedInfoBlocks
import net.rsprot.protocol.game.outgoing.info.worldentityinfo.WorldEntityAvatarExtendedInfoWriter
import net.rsprot.protocol.internal.game.outgoing.info.ExtendedInfo
import net.rsprot.protocol.internal.game.outgoing.info.encoder.OnDemandExtendedInfoEncoder
import net.rsprot.protocol.internal.game.outgoing.info.encoder.PrecomputedExtendedInfoEncoder
import net.rsprot.protocol.internal.game.outgoing.info.shared.extendedinfo.VisibleOps
import net.rsprot.protocol.internal.game.outgoing.info.worldentityinfo.encoder.WorldEntityExtendedInfoEncoders

public class WorldEntityAvatarExtendedInfoAndroidWriter :
    WorldEntityAvatarExtendedInfoWriter(
        OldSchoolClientType.ANDROID,
        WorldEntityExtendedInfoEncoders(
            OldSchoolClientType.ANDROID,
            WorldEntitySequenceEncoder(),
            AndroidWorldEntityVisibleOpsEncoder(),
        ),
    ) {
    private fun convertFlags(constantFlags: Int): Int {
        var clientFlags = 0
        if (constantFlags and WorldEntityAvatarExtendedInfo.SEQUENCE != 0) {
            clientFlags = clientFlags or SEQUENCE
        }
        if (constantFlags and WorldEntityAvatarExtendedInfo.VISIBLE_OPS != 0) {
            clientFlags = clientFlags or VISIBLE_OPS
        }
        return clientFlags
    }

    @Suppress("DuplicatedCode")
    override fun pExtendedInfo(
        buffer: JagByteBuf,
        flag: Int,
        blocks: WorldEntityAvatarExtendedInfoBlocks,
    ): Int {
        val clientFlag = convertFlags(flag)
        var outFlag = 0

        outFlag = outFlag or pCached(buffer, clientFlag, SEQUENCE, blocks.sequence)
        outFlag = outFlag or pCached(buffer, clientFlag, VISIBLE_OPS, blocks.visibleOps)
        return outFlag
    }

    private fun <T : ExtendedInfo<T, E>, E : PrecomputedExtendedInfoEncoder<T>> pCached(
        buffer: JagByteBuf,
        clientFlag: Int,
        blockFlag: Int,
        block: T,
    ): Int {
        if (clientFlag and blockFlag == 0) return 0
        val pos = buffer.writerIndex()
        return try {
            pCachedData(buffer, block)
            blockFlag
        } catch (e: Exception) {
            buffer.writerIndex(pos)
            logger.error(e) {
                "Unable to put cached mask data for $block"
            }
            0
        }
    }

    @Suppress("SameParameterValue", "unused")
    private fun <T : ExtendedInfo<T, E>, E : OnDemandExtendedInfoEncoder<T>> pOnDemand(
        buffer: JagByteBuf,
        clientFlag: Int,
        blockFlag: Int,
        block: T,
        localIndex: Int,
        observerIndex: Int,
    ): Int {
        if (clientFlag and blockFlag == 0) return 0
        val pos = buffer.writerIndex()
        return try {
            pOnDemandData(buffer, localIndex, block, observerIndex)
            blockFlag
        } catch (e: Exception) {
            buffer.writerIndex(pos)
            logger.error(e) {
                "Unable to put on demand mask data for $block"
            }
            0
        }
    }

    @Suppress("unused")
    private companion object {
        private val logger = InlineLogger()
        private const val VISIBLE_OPS: Int = 0x1
        private const val SEQUENCE: Int = 0x2
    }
}

/** World entity flag 0x1: [ops -b]. */
public class AndroidWorldEntityVisibleOpsEncoder : PrecomputedExtendedInfoEncoder<VisibleOps> {
    override fun precompute(
        alloc: ByteBufAllocator,
        huffmanCodecProvider: HuffmanCodecProvider,
        extendedInfo: VisibleOps,
    ): JagByteBuf = alloc.buffer(1, 1).toJagByteBuf().also { it.p1Alt2(extendedInfo.ops.toInt()) }
}
