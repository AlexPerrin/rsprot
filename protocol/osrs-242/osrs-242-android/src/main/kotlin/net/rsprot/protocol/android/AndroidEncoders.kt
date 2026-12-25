package net.rsprot.protocol.android

import net.rsprot.buffer.JagByteBuf
import net.rsprot.crypto.cipher.StreamCipher
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.game.outgoing.info.npcinfo.SetNpcUpdateOrigin
import net.rsprot.protocol.game.outgoing.info.playerinfo.PlayerInfoPacket
import net.rsprot.protocol.game.outgoing.info.worldentityinfo.WorldEntityInfo
import net.rsprot.protocol.game.outgoing.interfaces.IfCloseSub
import net.rsprot.protocol.game.outgoing.interfaces.IfOpenSub
import net.rsprot.protocol.game.outgoing.interfaces.IfSetAnim
import net.rsprot.protocol.game.outgoing.interfaces.IfSetNpcHead
import net.rsprot.protocol.game.outgoing.interfaces.IfSetNpcHeadActive
import net.rsprot.protocol.game.outgoing.interfaces.IfSetText
import net.rsprot.protocol.game.outgoing.interfaces.IfSetEventsV2
import net.rsprot.protocol.game.outgoing.interfaces.IfOpenTop
import net.rsprot.protocol.game.outgoing.logout.Logout
import net.rsprot.protocol.game.outgoing.map.StaticRebuildMessageV2
import net.rsprot.protocol.game.outgoing.misc.client.ServerTickEnd
import net.rsprot.protocol.game.outgoing.misc.player.UpdateRunEnergy
import net.rsprot.protocol.game.outgoing.misc.player.UpdateRunWeight
import net.rsprot.protocol.game.outgoing.misc.player.UpdateStatV2
import net.rsprot.protocol.game.outgoing.varp.VarpLarge
import net.rsprot.protocol.game.outgoing.varp.VarpSmall
import net.rsprot.protocol.game.outgoing.worldentity.SetActiveWorldV2
import net.rsprot.protocol.common.game.outgoing.inv.InventoryObject
import net.rsprot.protocol.game.outgoing.codec.inv.UpdateInvPartialEncoder
import net.rsprot.protocol.game.outgoing.inv.UpdateInvFull
import net.rsprot.protocol.game.outgoing.inv.UpdateInvPartial
import net.rsprot.protocol.game.outgoing.codec.npcinfo.NpcInfoLargeV6Encoder
import net.rsprot.protocol.game.outgoing.codec.npcinfo.NpcInfoSmallV6Encoder
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcInfoLargeV6
import net.rsprot.protocol.game.outgoing.info.npcinfo.NpcInfoSmallV6
import net.rsprot.protocol.game.outgoing.specific.ObjAddSpecific
import net.rsprot.protocol.game.outgoing.specific.ObjDelSpecific
import net.rsprot.protocol.game.outgoing.codec.misc.player.RunClientScriptEncoder
import net.rsprot.protocol.game.outgoing.misc.player.RunClientScript
import net.rsprot.protocol.message.OutgoingMessage
import net.rsprot.protocol.message.codec.MessageEncoder
import net.rsprot.protocol.util.pCombinedId
import net.rsprot.protocol.util.pCombinedIdAlt1
import net.rsprot.protocol.util.pCombinedIdAlt2
import net.rsprot.protocol.util.pCombinedIdAlt3
import net.rsprot.protocol.game.outgoing.misc.player.MessageGame
import net.rsprot.protocol.game.outgoing.codec.misc.player.MessageGameEncoder

// Each encoder mirrors the matching case of the Android packet dispatcher (242 Ghidra 0x5487d4).
// Client reads -> server writes: b^0x80 = p1Alt1, -b = p1Alt2, 128-b = p1Alt3,
// [lo^0x80, hi] = p2Alt3, [hi, lo^0x80] = p2Alt2, raw native int = p4Alt1 (little endian),
// byte-swapped native int/short = p4/p2 (big endian).

public class AndroidUpdateStatV2Encoder : MessageEncoder<UpdateStatV2> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_STAT_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateStatV2) {
        buffer.p1Alt3(message.currentLevel)
        buffer.p1(message.invisibleBoostedLevel)
        buffer.p1(message.stat)
        buffer.p4Alt1(message.experience)
    }
}

public class AndroidRebuildNormalV2Encoder : MessageEncoder<StaticRebuildMessageV2> {
    override val prot: ServerProt = AndroidGameServerProt.REBUILD_NORMAL_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: StaticRebuildMessageV2) {
        buffer.p2Alt3(message.zoneX)
        buffer.p2Alt3(message.worldArea)
        buffer.p2(message.zoneZ)
    }
}

public class AndroidUpdateInvFullEncoder : MessageEncoder<UpdateInvFull> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_INV_FULL

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateInvFull) {
        buffer.p4(message.combinedId)
        buffer.p2(message.inventoryId)
        val capacity = message.capacity
        buffer.p2(capacity)
        for (i in 0..<capacity) {
            val obj = message.getObject(i)
            if (obj == InventoryObject.NULL) {
                buffer.p2Alt1(0)
                buffer.p1Alt1(0)
                continue
            }
            buffer.p2Alt1(InventoryObject.getId(obj) + 1)
            val count = InventoryObject.getCount(obj)
            buffer.p1Alt1(count.coerceAtMost(0xFF))
            if (count >= 0xFF) buffer.p4Alt3(count)
        }
        message.returnInventory()
    }
}

public fun androidUpdateInvPartialEncoder(): MessageEncoder<UpdateInvPartial> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_INV_PARTIAL, UpdateInvPartialEncoder())

public class AndroidUpdateRunWeightEncoder : MessageEncoder<UpdateRunWeight> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_RUNWEIGHT

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateRunWeight) {
        buffer.p2(message.runweight)
    }
}

public class AndroidSetNpcUpdateOriginEncoder : MessageEncoder<SetNpcUpdateOrigin> {
    override val prot: ServerProt = AndroidGameServerProt.SET_NPC_UPDATE_ORIGIN

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: SetNpcUpdateOrigin) {
        buffer.p1(message.originX)
        buffer.p1(message.originZ)
    }
}

public class AndroidVarpSmallEncoder : MessageEncoder<VarpSmall> {
    override val prot: ServerProt = AndroidGameServerProt.VARP_SMALL

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: VarpSmall) {
        buffer.p2Alt1(message.id)
        buffer.p1Alt1(message.value)
    }
}

public class AndroidLogoutEncoder : MessageEncoder<Logout> {
    override val prot: ServerProt = AndroidGameServerProt.LOGOUT

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: Logout) {
    }
}

public class AndroidServerTickEndEncoder : MessageEncoder<ServerTickEnd> {
    override val prot: ServerProt = AndroidGameServerProt.SERVER_TICK_END

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ServerTickEnd) {
    }
}

public class AndroidIfSetEventsV2Encoder : MessageEncoder<IfSetEventsV2> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETEVENTS_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetEventsV2) {
        buffer.pCombinedId(message.combinedId)
        buffer.p4(message.events1)
        buffer.p2(message.start)
        buffer.p4(message.events2)
        buffer.p2Alt3(message.end)
    }
}

public class AndroidVarpLargeEncoder : MessageEncoder<VarpLarge> {
    override val prot: ServerProt = AndroidGameServerProt.VARP_LARGE

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: VarpLarge) {
        buffer.p2Alt3(message.id)
        buffer.p4(message.value)
    }
}

public class AndroidIfOpenSubEncoder : MessageEncoder<IfOpenSub> {
    override val prot: ServerProt = AndroidGameServerProt.IF_OPENSUB

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfOpenSub) {
        buffer.p1(message.type)
        buffer.pCombinedIdAlt2(message.destinationCombinedId)
        buffer.p2Alt1(message.interfaceId)
    }
}

public class AndroidIfOpenTopEncoder : MessageEncoder<IfOpenTop> {
    override val prot: ServerProt = AndroidGameServerProt.IF_OPENTOP

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfOpenTop) {
        buffer.p2(message.interfaceId)
    }
}

public class AndroidPlayerInfoEncoder : MessageEncoder<PlayerInfoPacket> {
    override val prot: ServerProt = AndroidGameServerProt.PLAYER_INFO

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: PlayerInfoPacket) {
        buffer.buffer.writeBytes(message.content())
    }
}

public class AndroidSetActiveWorldV2Encoder : MessageEncoder<SetActiveWorldV2> {
    override val prot: ServerProt = AndroidGameServerProt.SET_ACTIVE_WORLD_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: SetActiveWorldV2) {
        when (val type = message.worldType) {
            is SetActiveWorldV2.RootWorldType -> {
                buffer.p2(WorldEntityInfo.ROOT_WORLD)
                buffer.p1(type.activeLevel)
            }
            is SetActiveWorldV2.DynamicWorldType -> {
                buffer.p2(type.index)
                buffer.p1(type.activeLevel)
            }
        }
    }
}

public class AndroidUpdateRunEnergyEncoder : MessageEncoder<UpdateRunEnergy> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_RUNENERGY

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateRunEnergy) {
        buffer.p2(message.runenergy)
    }
}

/**
 * A desktop encoder reused under an Android opcode, for packets whose case in the dispatcher
 * reads exactly the desktop layout.
 */
public class AndroidDelegatingEncoder<T : OutgoingMessage>(
    override val prot: ServerProt,
    private val delegate: MessageEncoder<T>,
) : MessageEncoder<T> {
    // URL_OPEN's payload is ISAAC-encrypted byte by byte; the Android reader
    // decrypts it the same way, so the flag must carry over.
    override val encryptedPayload: Boolean
        get() = delegate.encryptedPayload

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: T) {
        delegate.encode(streamCipher, buffer, message)
    }
}

public fun androidMessageGameEncoder(): MessageEncoder<MessageGame> =
    AndroidDelegatingEncoder(AndroidGameServerProt.MESSAGE_GAME, MessageGameEncoder())

public fun androidNpcInfoSmallV6Encoder(): MessageEncoder<NpcInfoSmallV6> =
    AndroidDelegatingEncoder(AndroidGameServerProt.NPC_INFO_SMALL_V6, NpcInfoSmallV6Encoder())

public fun androidNpcInfoLargeV6Encoder(): MessageEncoder<NpcInfoLargeV6> =
    AndroidDelegatingEncoder(AndroidGameServerProt.NPC_INFO_LARGE_V6, NpcInfoLargeV6Encoder())

public class AndroidObjAddSpecificEncoder : MessageEncoder<ObjAddSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.OBJ_ADD_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ObjAddSpecific) {
        buffer.p1Alt1(message.ownershipType)
        buffer.p4Alt3(message.coordGrid.packed)
        buffer.p1Alt2(message.opFlags.toInt())
        buffer.p2Alt3(message.timeUntilDespawn)
        buffer.p2Alt3(message.timeUntilPublic)
        buffer.p2Alt3(message.id)
        buffer.p4(message.quantity)
        buffer.p1Alt1(if (message.neverBecomesPublic) 1 else 0)
    }
}

public class AndroidObjDelSpecificEncoder : MessageEncoder<ObjDelSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.OBJ_DEL_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ObjDelSpecific) {
        buffer.p4(message.quantity)
        buffer.p4Alt1(message.coordGrid.packed)
        buffer.p2(message.id)
    }
}

public class AndroidIfSetAnimEncoder : MessageEncoder<IfSetAnim> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETANIM

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetAnim) {
        buffer.pCombinedIdAlt3(message.combinedId)
        buffer.p2Alt2(message.anim)
    }
}

public class AndroidIfSetNpcHeadActiveEncoder : MessageEncoder<IfSetNpcHeadActive> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETNPCHEAD_ACTIVE

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetNpcHeadActive) {
        buffer.p2Alt2(message.index)
        buffer.pCombinedIdAlt1(message.combinedId)
    }
}

public class AndroidIfSetNpcHeadEncoder : MessageEncoder<IfSetNpcHead> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETNPCHEAD

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetNpcHead) {
        buffer.pCombinedIdAlt2(message.combinedId)
        buffer.p2Alt1(message.npc)
    }
}

public class AndroidIfCloseSubEncoder : MessageEncoder<IfCloseSub> {
    override val prot: ServerProt = AndroidGameServerProt.IF_CLOSESUB

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfCloseSub) {
        buffer.p4(message.combinedId)
    }
}

public class AndroidIfSetTextEncoder : MessageEncoder<IfSetText> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETTEXT

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetText) {
        buffer.pjstr(message.text)
        buffer.pCombinedId(message.combinedId)
    }
}

public fun androidRunClientScriptEncoder(): MessageEncoder<RunClientScript> =
    AndroidDelegatingEncoder(AndroidGameServerProt.RUNCLIENTSCRIPT, RunClientScriptEncoder())

public class AndroidIfSetHideEncoder : MessageEncoder<net.rsprot.protocol.game.outgoing.interfaces.IfSetHide> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETHIDE

    override fun encode(
        streamCipher: StreamCipher,
        buffer: JagByteBuf,
        message: net.rsprot.protocol.game.outgoing.interfaces.IfSetHide,
    ) {
        buffer.pCombinedId(message.combinedId)
        buffer.p1Alt2(if (message.hidden) 1 else 0)
    }
}

public class AndroidIfSetPlayerHeadEncoder : MessageEncoder<net.rsprot.protocol.game.outgoing.interfaces.IfSetPlayerHead> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETPLAYERHEAD

    override fun encode(
        streamCipher: StreamCipher,
        buffer: JagByteBuf,
        message: net.rsprot.protocol.game.outgoing.interfaces.IfSetPlayerHead,
    ) {
        buffer.pCombinedIdAlt1(message.combinedId)
    }
}
