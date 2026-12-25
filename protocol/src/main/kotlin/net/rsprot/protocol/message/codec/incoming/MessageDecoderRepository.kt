package net.rsprot.protocol.message.codec.incoming

import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.ProtRepository
import net.rsprot.protocol.message.IncomingMessage
import net.rsprot.protocol.message.codec.MessageDecoder

public class MessageDecoderRepository<out P : ClientProt> internal constructor(
    private val protRepository: ProtRepository<P>,
    private val decoders: Array<MessageDecoder<*>?>,
    private val decoderToMessageClassMap: Map<Class<out MessageDecoder<IncomingMessage>>, Class<out IncomingMessage>>,
    private val messageClassesByOpcode: Array<Class<out IncomingMessage>?> = emptyArray(),
) {
    /**
     * Message class bound for [opcode]. Unlike the decoder-class lookup this stays correct when one
     * decoder class (e.g. a delegating wrapper) is bound under several opcodes.
     */
    public fun getMessageClass(opcode: Int): Class<out IncomingMessage>? = messageClassesByOpcode.getOrNull(opcode)

    public fun getDecoder(opcode: Int): MessageDecoder<*> =
        decoders[opcode]
            ?: throw IllegalArgumentException("Opcode $opcode is not registered.")

    public fun getDecoderOrNull(opcode: Int): MessageDecoder<*>? = decoders[opcode]

    public fun getMessageClass(decoderClazz: Class<out MessageDecoder<IncomingMessage>>): Class<out IncomingMessage> =
        requireNotNull(decoderToMessageClassMap[decoderClazz]) {
            "Message class does not exist for $decoderClazz"
        }

    public fun getSize(opcode: Int): Int = protRepository.getSize(opcode)
}
