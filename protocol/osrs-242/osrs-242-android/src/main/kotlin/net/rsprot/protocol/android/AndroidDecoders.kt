package net.rsprot.protocol.android

import net.rsprot.protocol.game.incoming.codec.messaging.MessagePrivateDecoder
import net.rsprot.protocol.game.incoming.messaging.MessagePrivate
import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.compression.provider.HuffmanCodecProvider
import net.rsprot.protocol.game.incoming.buttons.If3Button
import net.rsprot.protocol.game.incoming.codec.buttons.IfButtonXDecoder
import net.rsprot.protocol.game.incoming.codec.messaging.MessagePublicDecoder
import net.rsprot.protocol.game.incoming.codec.misc.user.ClientCheatDecoder
import net.rsprot.protocol.game.incoming.messaging.MessagePublic
import net.rsprot.protocol.game.incoming.misc.user.ClientCheat
import net.rsprot.protocol.game.incoming.misc.user.MoveGameClick
import net.rsprot.protocol.message.IncomingMessage
import net.rsprot.protocol.game.incoming.resumed.ResumePauseButton
import net.rsprot.protocol.util.CombinedId
import net.rsprot.protocol.message.codec.MessageDecoder

// Client packets of the 242 client, from each sender (calls to the packet constructor 0x7aabec).

/** MOVE_GAMECLICK (74): keyCombination p1, z p2a1, x p2a2. */
public class AndroidMoveGameClickDecoder : MessageDecoder<MoveGameClick> {
    override val prot: ClientProt = AndroidGameClientProt.MOVE_GAMECLICK

    override fun decode(buffer: JagByteBuf): MoveGameClick {
        val keyCombination = buffer.g1()
        val z = buffer.g2Alt1()
        val x = buffer.g2Alt2()
        return MoveGameClick(x, z, keyCombination)
    }
}

/**
 * A desktop decoder reused under an Android opcode, for packets whose payload layout was observed
 * to match desktop byte for byte.
 */
public class AndroidDelegatingDecoder<T : IncomingMessage>(
    override val prot: ClientProt,
    private val delegate: MessageDecoder<T>,
) : MessageDecoder<T> {
    override fun decode(buffer: JagByteBuf): T = delegate.decode(buffer)
}

public fun androidClientCheatDecoder(): MessageDecoder<ClientCheat> =
    AndroidDelegatingDecoder(AndroidGameClientProt.CLIENT_CHEAT, ClientCheatDecoder())

public fun androidMessagePublicDecoder(huffman: HuffmanCodecProvider): MessageDecoder<MessagePublic> =
    AndroidDelegatingDecoder(AndroidGameClientProt.MESSAGE_PUBLIC, MessagePublicDecoder(huffman))

public fun androidMessagePrivateDecoder(huffman: HuffmanCodecProvider): MessageDecoder<MessagePrivate> =
    AndroidDelegatingDecoder(AndroidGameClientProt.MESSAGE_PRIVATE, MessagePrivateDecoder(huffman))

public fun androidIfButtonXDecoder(): MessageDecoder<If3Button> =
    AndroidDelegatingDecoder(AndroidGameClientProt.IF_BUTTONX, IfButtonXDecoder())

/** RESUME_PAUSEBUTTON (45): combinedId p4, sub p2a1. */
public class AndroidResumePauseButtonDecoder : MessageDecoder<ResumePauseButton> {
    override val prot: ClientProt = AndroidGameClientProt.RESUME_PAUSEBUTTON

    override fun decode(buffer: JagByteBuf): ResumePauseButton {
        val combinedId = buffer.g4()
        val sub = buffer.g2Alt1()
        return ResumePauseButton(CombinedId(combinedId), sub)
    }
}

/**
 * Reads one field with the transform named by [t]: `p1`, `p1a1` (b+128), `p1a2` (-b), `p1a3`
 * (128-b), `p2` (big endian), `p2a1` (little endian), `p2a2` ([hi][lo+128]), `p2a3` ([lo+128][hi]),
 * `p3` .. `p3a3` and `p4` .. `p4a3` as RSProt's g3/g4 Alt reads.
 */
internal fun JagByteBuf.readField(t: String): Int =
    when (t) {
        "p1" -> g1()
        "p1a1" -> g1Alt1()
        "p1a2" -> g1Alt2()
        "p1a3" -> g1Alt3()
        "p2" -> g2()
        "p2a1" -> g2Alt1()
        "p2a2" -> g2Alt2()
        "p2a3" -> g2Alt3()
        "p3" -> g3()
        "p3a1" -> g3Alt1()
        "p3a2" -> g3Alt2()
        "p3a3" -> g3Alt3()
        "p4" -> g4()
        "p4a1" -> g4Alt1()
        "p4a2" -> g4Alt2()
        "p4a3" -> g4Alt3()
        else -> error("unknown field transform $t")
    }

/** Decodes a fixed field list given as "name:transform" pairs, in wire order. */
internal fun JagByteBuf.readFields(spec: String): Map<String, Int> {
    val out = HashMap<String, Int>()
    for (f in spec.split(' ')) {
        val (name, t) = f.split(':')
        out[name] = readField(t)
    }
    return out
}

/** OPLOC1..5 (V2: 2-byte loc id) and OPLOC1_V3..5_V3 (3-byte id, sent at revision 242). */
public class AndroidOpLocDecoder(
    override val prot: ClientProt,
    private val op: Int,
    private val spec: String,
) : MessageDecoder<net.rsprot.protocol.game.incoming.locs.OpLocV2> {
    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.locs.OpLocV2 {
        val f = buffer.readFields(spec)
        return net.rsprot.protocol.game.incoming.locs.OpLocV2(
            f.getValue("id"), f.getValue("x"), f.getValue("z"), f.getValue("ctrl") == 1, op, f.getValue("subop"),
        )
    }
}

public class AndroidOpLocV3Decoder(
    override val prot: ClientProt,
    private val op: Int,
    private val spec: String,
) : MessageDecoder<net.rsprot.protocol.game.incoming.locs.OpLocV3> {
    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.locs.OpLocV3 {
        val f = buffer.readFields(spec)
        return net.rsprot.protocol.game.incoming.locs.OpLocV3(
            f.getValue("id"), f.getValue("x"), f.getValue("z"), f.getValue("ctrl") == 1, op, f.getValue("subop"),
        )
    }
}

public class AndroidOpObjDecoder(
    override val prot: ClientProt,
    private val op: Int,
    private val spec: String,
) : MessageDecoder<net.rsprot.protocol.game.incoming.objs.OpObjV2> {
    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.objs.OpObjV2 {
        val f = buffer.readFields(spec)
        return net.rsprot.protocol.game.incoming.objs.OpObjV2(
            f.getValue("id"), f.getValue("x"), f.getValue("z"), f.getValue("ctrl") == 1, op, f.getValue("subop"),
        )
    }
}

public class AndroidOpNpcDecoder(
    override val prot: ClientProt,
    private val op: Int,
    private val spec: String,
) : MessageDecoder<net.rsprot.protocol.game.incoming.npcs.OpNpcV2> {
    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.npcs.OpNpcV2 {
        val f = buffer.readFields(spec)
        return net.rsprot.protocol.game.incoming.npcs.OpNpcV2(
            f.getValue("index"), f.getValue("ctrl") == 1, op, f.getValue("subop"),
        )
    }
}

internal val ANDROID_OPLOC: List<Triple<AndroidGameClientProt, Int, String>> =
    listOf(
        Triple(AndroidGameClientProt.OPLOC1, 1, "subop:p1 x:p2a2 id:p2 z:p2a2 ctrl:p1"),
        Triple(AndroidGameClientProt.OPLOC2, 2, "z:p2 subop:p1a3 x:p2a1 id:p2a3 ctrl:p1a1"),
        Triple(AndroidGameClientProt.OPLOC3, 3, "id:p2 ctrl:p1a1 z:p2 subop:p1a1 x:p2a2"),
        Triple(AndroidGameClientProt.OPLOC4, 4, "x:p2a1 z:p2a2 id:p2 subop:p1 ctrl:p1"),
        Triple(AndroidGameClientProt.OPLOC5, 5, "subop:p1a3 ctrl:p1a1 x:p2a3 id:p2a2 z:p2a3"),
    )

internal val ANDROID_OPLOC_V3: List<Triple<AndroidGameClientProt, Int, String>> =
    listOf(
        Triple(AndroidGameClientProt.OPLOC1_V3, 1, "x:p2a3 z:p2 subop:p1a2 id:p3a1 ctrl:p1"),
        Triple(AndroidGameClientProt.OPLOC2_V3, 2, "z:p2a2 subop:p1a3 id:p3a2 ctrl:p1a2 x:p2a1"),
        Triple(AndroidGameClientProt.OPLOC3_V3, 3, "subop:p1a3 x:p2a2 id:p3a1 z:p2a1 ctrl:p1a1"),
        Triple(AndroidGameClientProt.OPLOC4_V3, 4, "subop:p1 ctrl:p1a1 z:p2a2 id:p3a1 x:p2a2"),
        Triple(AndroidGameClientProt.OPLOC5_V3, 5, "id:p3a1 x:p2a1 subop:p1a2 ctrl:p1a1 z:p2a2"),
    )

internal val ANDROID_OPOBJ: List<Triple<AndroidGameClientProt, Int, String>> =
    listOf(
        Triple(AndroidGameClientProt.OPOBJ1, 1, "z:p2a3 x:p2 ctrl:p1a2 id:p2a3 subop:p1"),
        Triple(AndroidGameClientProt.OPOBJ2, 2, "id:p2a1 subop:p1a1 ctrl:p1a3 z:p2 x:p2a2"),
        Triple(AndroidGameClientProt.OPOBJ3, 3, "ctrl:p1a3 subop:p1a1 z:p2a3 x:p2a3 id:p2a1"),
        Triple(AndroidGameClientProt.OPOBJ4, 4, "ctrl:p1 id:p2 z:p2a3 subop:p1a3 x:p2"),
        Triple(AndroidGameClientProt.OPOBJ5, 5, "x:p2a3 subop:p1a1 id:p2a1 ctrl:p1 z:p2a3"),
    )

internal val ANDROID_OPNPC: List<Triple<AndroidGameClientProt, Int, String>> =
    listOf(
        Triple(AndroidGameClientProt.OPNPC1, 1, "subop:p1a2 ctrl:p1a3 index:p2a1"),
        Triple(AndroidGameClientProt.OPNPC2, 2, "ctrl:p1a1 subop:p1a2 index:p2"),
        Triple(AndroidGameClientProt.OPNPC3, 3, "index:p2a1 subop:p1a2 ctrl:p1a3"),
        Triple(AndroidGameClientProt.OPNPC4, 4, "index:p2a1 subop:p1a2 ctrl:p1a1"),
        Triple(AndroidGameClientProt.OPNPC5, 5, "ctrl:p1 index:p2a3 subop:p1a1"),
    )

/**
 * "Use selected item/spell on" packets. Fields: comb = selected component (interface << 16 |
 * component), sub = selected slot, obj = selected obj.
 */
public class AndroidOpLocTV1Decoder : MessageDecoder<net.rsprot.protocol.game.incoming.locs.OpLocTV1> {
    override val prot: ClientProt = AndroidGameClientProt.OPLOCT_V1

    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.locs.OpLocTV1 {
        val f = buffer.readFields("x:p2 ctrl:p1a2 z:p2a1 obj:p2 comb:p4a3 id:p2a3 sub:p2")
        return net.rsprot.protocol.game.incoming.locs.OpLocTV1(
            f.getValue("id"), f.getValue("x"), f.getValue("z"), f.getValue("ctrl") == 1,
            CombinedId(f.getValue("comb")), f.getValue("sub"), f.getValue("obj"),
        )
    }
}

public class AndroidOpLocTV2Decoder : MessageDecoder<net.rsprot.protocol.game.incoming.locs.OpLocTV2> {
    override val prot: ClientProt = AndroidGameClientProt.OPLOCT_V2

    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.locs.OpLocTV2 {
        val f = buffer.readFields("comb:p4a3 sub:p2a1 z:p2a2 x:p2a3 obj:p2a3 id:p3a3 ctrl:p1")
        return net.rsprot.protocol.game.incoming.locs.OpLocTV2(
            f.getValue("id"), f.getValue("x"), f.getValue("z"), f.getValue("ctrl") == 1,
            CombinedId(f.getValue("comb")), f.getValue("sub"), f.getValue("obj"),
        )
    }
}

public class AndroidOpObjTDecoder : MessageDecoder<net.rsprot.protocol.game.incoming.objs.OpObjT> {
    override val prot: ClientProt = AndroidGameClientProt.OPOBJT

    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.objs.OpObjT {
        val f = buffer.readFields("x:p2 ctrl:p1a1 comb:p4a3 z:p2a1 sub:p2a2 id:p2 obj:p2a3")
        return net.rsprot.protocol.game.incoming.objs.OpObjT(
            f.getValue("id"), f.getValue("x"), f.getValue("z"), f.getValue("ctrl") == 1,
            CombinedId(f.getValue("comb")), f.getValue("sub"), f.getValue("obj"),
        )
    }
}

public class AndroidOpNpcTDecoder : MessageDecoder<net.rsprot.protocol.game.incoming.npcs.OpNpcT> {
    override val prot: ClientProt = AndroidGameClientProt.OPNPCT

    override fun decode(buffer: JagByteBuf): net.rsprot.protocol.game.incoming.npcs.OpNpcT {
        val f = buffer.readFields("index:p2a1 comb:p4a3 ctrl:p1a2 sub:p2 obj:p2a2")
        return net.rsprot.protocol.game.incoming.npcs.OpNpcT(
            f.getValue("index"), f.getValue("ctrl") == 1,
            CombinedId(f.getValue("comb")), f.getValue("sub"), f.getValue("obj"),
        )
    }
}
