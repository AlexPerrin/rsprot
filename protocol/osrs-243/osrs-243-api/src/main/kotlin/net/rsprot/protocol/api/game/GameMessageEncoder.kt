package net.rsprot.protocol.api.game

import com.github.michaelbull.logging.InlineLogger
import io.netty.buffer.ByteBuf
import io.netty.buffer.ByteBufUtil
import io.netty.channel.ChannelHandlerContext
import net.rsprot.crypto.cipher.StreamCipher
import net.rsprot.protocol.api.NetworkService
import net.rsprot.protocol.api.OutgoingPacketTrace
import net.rsprot.protocol.api.encoder.OutgoingMessageEncoder
import net.rsprot.protocol.api.handlers.OutgoingMessageSizeEstimator
import net.rsprot.protocol.channel.binaryStreamOrNull
import net.rsprot.protocol.channel.hostAddress
import net.rsprot.protocol.common.client.OldSchoolClientType
import net.rsprot.protocol.message.codec.outgoing.MessageEncoderRepository

/**
 * The game messages encoder, following the traditional outgoing message encoder.
 */
public class GameMessageEncoder(
    public val networkService: NetworkService<*>,
    override val cipher: StreamCipher,
    private val client: OldSchoolClientType,
) : OutgoingMessageEncoder() {
    private var tracedPackets: Int = 0

    override val repository: MessageEncoderRepository<*> =
        networkService.encoderRepositories.gameMessageEncoderRepositories[client]
    override val validate: Boolean = true
    override val estimator: OutgoingMessageSizeEstimator = networkService.messageSizeEstimator

    override fun handlerAdded(ctx: ChannelHandlerContext) {
        this.stream = ctx.channel().binaryStreamOrNull()
    }

    override fun onMessageWritten(
        ctx: ChannelHandlerContext,
        opcode: Int,
        payloadSize: Int,
    ) {
        networkService
            .trafficMonitor
            .gameChannelTrafficMonitor
            .incrementOutgoingPackets(ctx.hostAddress(), opcode, payloadSize)
    }

    override fun traceOutgoing(
        opcode: Int,
        messageClass: String,
        buf: ByteBuf?,
        payloadStart: Int,
        payloadSize: Int,
        child: Boolean,
    ) {
        if (client != OldSchoolClientType.ANDROID) return
        if (tracedPackets >= OutgoingPacketTrace.loginPackets) return
        val n = ++tracedPackets
        val bytes =
            if (buf == null || payloadSize <= 0) {
                ""
            } else {
                ByteBufUtil.hexDump(buf, payloadStart, minOf(payloadSize, OutgoingPacketTrace.MAX_BYTES))
            }
        val indent = if (child) "  " else ""
        logger.info { "OUT #$n ${indent}op=$opcode len=$payloadSize $messageClass $bytes" }
    }

    override fun mapOpcode(opcode: Int): Int {
        val mapper = networkService.serverToClientOpcodeMapper ?: return opcode
        return mapper.map(opcode)
    }

    private companion object {
        private val logger = InlineLogger()
    }
}
