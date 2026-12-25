package net.rsprot.protocol.android

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.cipher.StreamCipher
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.ServerProtCategory
import net.rsprot.protocol.game.outgoing.GameServerProtCategory
import net.rsprot.protocol.game.outgoing.zone.header.UpdateZoneFullFollowsV2
import net.rsprot.protocol.game.outgoing.zone.header.UpdateZonePartialFollowsV2
import net.rsprot.protocol.game.outgoing.zone.payload.LocAddChangeV3
import net.rsprot.protocol.game.outgoing.zone.payload.LocAddChangeV4
import net.rsprot.protocol.game.outgoing.zone.payload.LocDel
import net.rsprot.protocol.game.outgoing.zone.payload.ObjAddV3
import net.rsprot.protocol.game.outgoing.zone.payload.ObjDelV3
import net.rsprot.protocol.game.outgoing.zone.payload.LocAnim
import net.rsprot.protocol.game.outgoing.zone.payload.MapAnim
import net.rsprot.protocol.game.outgoing.zone.payload.MapProjAnimV5
import net.rsprot.protocol.game.outgoing.zone.payload.ObjCountV2
import net.rsprot.protocol.game.outgoing.zone.payload.ObjCustomise
import net.rsprot.protocol.game.outgoing.zone.payload.ObjEnabledOps
import net.rsprot.protocol.game.outgoing.zone.payload.ObjUncustomise
import net.rsprot.protocol.game.outgoing.zone.payload.ScriptedProjAdd
import net.rsprot.protocol.game.outgoing.zone.payload.ScriptedProjChange
import net.rsprot.protocol.game.outgoing.zone.payload.SoundAreaV2
import net.rsprot.protocol.message.OutgoingGameMessage
import net.rsprot.protocol.message.ZoneProt
import net.rsprot.protocol.message.codec.MessageEncoder

// Zone packets. The client keeps a zone base (x, z in build-area tiles, level) set by the
// UPDATE_ZONE_* headers; zone prots carry a packed coord-in-zone (x << 4 | z). Zone prots are
// handled by one function (243.2 Ghidra 0x577010) switching on an Android-specific index, which is
// also the sub-opcode inside UPDATE_ZONE_PARTIAL_ENCLOSED_V2 (see [AndroidZoneProts]).

public class AndroidUpdateZonePartialFollowsEncoder : MessageEncoder<UpdateZonePartialFollowsV2> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_ZONE_PARTIAL_FOLLOWS_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateZonePartialFollowsV2) {
        buffer.p1(message.zoneZ)
        buffer.p1Alt3(message.zoneX)
        buffer.p1(message.level)
    }
}

/** Clears the zone's objs/locs changes first. */
public class AndroidUpdateZoneFullFollowsEncoder : MessageEncoder<UpdateZoneFullFollowsV2> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_ZONE_FULL_FOLLOWS_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateZoneFullFollowsV2) {
        buffer.p1Alt1(message.level)
        buffer.p1Alt1(message.zoneX)
        buffer.p1Alt1(message.zoneZ)
    }
}

/**
 * The zone header, then (index p1, zone prot payload)* to the end.
 * Build [payload] with [AndroidZoneProts.encode].
 */
public class AndroidUpdateZonePartialEnclosed(
    public val zoneX: Int,
    public val zoneZ: Int,
    public val level: Int,
    public val payload: ByteArray,
) : OutgoingGameMessage {
    override val category: ServerProtCategory
        get() = GameServerProtCategory.HIGH_PRIORITY_PROT

    override fun estimateSize(): Int = 3 * Byte.SIZE_BYTES + payload.size

    override fun toString(): String =
        "AndroidUpdateZonePartialEnclosed(zoneX=$zoneX, zoneZ=$zoneZ, level=$level, payload=${payload.size} bytes)"
}

public class AndroidUpdateZonePartialEnclosedEncoder : MessageEncoder<AndroidUpdateZonePartialEnclosed> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: AndroidUpdateZonePartialEnclosed) {
        buffer.p1Alt3(message.zoneX)
        buffer.p1Alt1(message.level)
        buffer.p1Alt1(message.zoneZ)
        buffer.buffer.writeBytes(message.payload)
    }
}

/** Zone prot payloads with their Android index, for UPDATE_ZONE_PARTIAL_ENCLOSED_V2. */
public object AndroidZoneProts {
    public const val LOC_ADD_CHANGE_V3: Int = 0
    public const val SCRIPTEDPROJ_ADD: Int = 1
    public const val OBJ_UNCUSTOMISE: Int = 2
    public const val LOC_ADD_CHANGE_V4: Int = 3
    public const val OBJ_DEL_V3: Int = 4
    public const val LOC_MERGE: Int = 5
    public const val MAP_PROJANIM_V5: Int = 6
    public const val OBJ_CUSTOMISE: Int = 7
    public const val OBJ_COUNT_V2: Int = 8
    public const val SOUND_AREA_V2: Int = 9
    public const val LOC_ANIM: Int = 10
    public const val OBJ_ENABLED_OPS: Int = 11
    public const val SCRIPTEDPROJ_CHANGE: Int = 12
    public const val MAP_ANIM: Int = 13
    public const val OBJ_ADD_V3: Int = 14
    public const val LOC_DEL: Int = 15

    /** Writes [message]'s Android index and payload; false if it is not a known zone prot. */
    public fun write(buf: JagByteBuf, message: ZoneProt): Boolean {
        when (message) {
            is MapAnim -> { buf.p1(MAP_ANIM); writeMapAnim(buf, message) }
            is LocAddChangeV3 -> { buf.p1(LOC_ADD_CHANGE_V3); writeLocAddChange(buf, message) }
            is LocAddChangeV4 -> { buf.p1(LOC_ADD_CHANGE_V4); writeLocAddChangeV3(buf, message) }
            is LocAnim -> { buf.p1(LOC_ANIM); writeLocAnim(buf, message) }
            is ObjEnabledOps -> { buf.p1(OBJ_ENABLED_OPS); writeObjEnabledOps(buf, message) }
            is ObjUncustomise -> { buf.p1(OBJ_UNCUSTOMISE); writeObjUncustomise(buf, message) }
            is ObjDelV3 -> { buf.p1(OBJ_DEL_V3); writeObjDel(buf, message) }
            is MapProjAnimV5 -> { buf.p1(MAP_PROJANIM_V5); writeMapProjAnim(buf, message) }
            is ObjCustomise -> { buf.p1(OBJ_CUSTOMISE); writeObjCustomise(buf, message) }
            is ObjCountV2 -> { buf.p1(OBJ_COUNT_V2); writeObjCount(buf, message) }
            is LocDel -> { buf.p1(LOC_DEL); writeLocDel(buf, message) }
            is ObjAddV3 -> { buf.p1(OBJ_ADD_V3); writeObjAdd(buf, message) }
            is ScriptedProjAdd -> { buf.p1(SCRIPTEDPROJ_ADD); writeScriptedProjAdd(buf, message) }
            is SoundAreaV2 -> { buf.p1(SOUND_AREA_V2); writeSoundArea(buf, message) }
            is ScriptedProjChange -> { buf.p1(SCRIPTEDPROJ_CHANGE); writeScriptedProjChange(buf, message) }
            else -> return false
        }
        return true
    }

    /** Encodes [messages] as index + payload each. */
    public fun encode(messages: List<ZoneProt>): ByteArray {
        val buf = Unpooled.buffer().toJagByteBuf()
        try {
            for (message in messages) {
                check(write(buf, message)) { "Zone prot not mapped for Android: $message" }
            }
            val out = ByteArray(buf.buffer.readableBytes())
            buf.buffer.readBytes(out)
            return out
        } finally {
            buf.buffer.release()
        }
    }

    internal fun writeLocAddChange(buffer: JagByteBuf, message: LocAddChangeV3) {
        buffer.p1(message.opFlags.toInt())
        buffer.p1(message.coordInZonePacked)
        buffer.p2Alt2(message.id)
        buffer.p1(message.locPropertiesPacked)
        val ops = message.ops
        buffer.p1(ops?.size ?: 0)
        if (ops != null) {
            for ((key, value) in ops) {
                buffer.p1Alt1(key.toInt() - 1)
                buffer.pjstr(value)
            }
        }
    }

    internal fun writeLocAddChangeV3(buffer: JagByteBuf, message: LocAddChangeV4) {
        val ops = message.ops
        buffer.p1Alt2(ops?.size ?: 0)
        if (ops != null) {
            for ((key, value) in ops) {
                buffer.p1(key.toInt() - 1)
                buffer.pjstr(value)
            }
        }
        buffer.p1Alt2(message.locPropertiesPacked)
        buffer.p1(message.coordInZonePacked)
        buffer.p3Alt1(message.id)
        buffer.p1Alt3(message.opFlags.toInt())
    }

    internal fun writeMapAnim(buffer: JagByteBuf, message: MapAnim) {
        buffer.p2Alt2(message.delay)
        buffer.p1(message.coordInZonePacked)
        buffer.p2Alt3(message.id)
        buffer.p1Alt2(message.height)
    }

    internal fun writeLocAnim(buffer: JagByteBuf, message: LocAnim) {
        buffer.p1Alt2(message.coordInZonePacked)
        buffer.p2Alt1(message.id)
        buffer.p1(message.locPropertiesPacked)
    }

    internal fun writeObjEnabledOps(buffer: JagByteBuf, message: ObjEnabledOps) {
        buffer.p1(message.coordInZonePacked)
        buffer.p1Alt1(message.opFlags.toInt())
        buffer.p2(message.id)
    }

    internal fun writeObjUncustomise(buffer: JagByteBuf, message: ObjUncustomise) {
        buffer.p4Alt2(message.quantity)
        buffer.p2(message.id)
        buffer.p1(message.coordInZonePacked)
    }

    internal fun writeMapProjAnim(buffer: JagByteBuf, message: MapProjAnimV5) {
        buffer.p2(message.endTime)
        buffer.p1(message.angle)
        buffer.p3Alt1(message.sourceIndex)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2(message.id)
        buffer.p2Alt3(message.progress)
        buffer.p2Alt2(message.startHeight)
        buffer.p2(message.endHeight)
        buffer.p2Alt2(message.startTime)
        buffer.p4Alt3(message.end.packed)
        buffer.p3Alt3(message.targetIndex)
    }

    /** Model/recol/retex roles follow the client's argument slots. */
    internal fun writeObjCustomise(buffer: JagByteBuf, message: ObjCustomise) {
        buffer.p1(message.coordInZonePacked)
        buffer.p2(message.id)
        buffer.p4Alt3(message.quantity)
        buffer.p2Alt2(message.recolIndex)
        buffer.p2(message.retex)
        buffer.p2Alt3(message.recol)
        buffer.p2Alt1(message.model)
        buffer.p2(message.retexIndex)
    }

    internal fun writeObjCount(buffer: JagByteBuf, message: ObjCountV2) {
        buffer.p4Alt2(message.oldQuantity)
        buffer.p2(message.id)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p4Alt1(message.newQuantity)
    }

    internal fun writeScriptedProjAdd(buffer: JagByteBuf, message: ScriptedProjAdd) {
        buffer.p2Alt2(message.startTime)
        buffer.p2Alt1(message.targetHeight)
        buffer.p2Alt1(message.targetOffsetX)
        buffer.p4Alt1(message.targetCoord.packed)
        buffer.p2Alt1(message.sourceOffsetZ)
        buffer.p2Alt1(message.sourceOffsetX)
        buffer.p2Alt2(message.id)
        buffer.p2(message.curveScriptA)
        buffer.p3(message.targetIndex)
        buffer.p1Alt2(message.coordInZonePacked)
        buffer.p2Alt3(message.curveScriptT)
        buffer.p2Alt3(message.slot)
        buffer.p2(message.targetOffsetZ)
        buffer.p2Alt1(message.sourceHeight)
        buffer.p2Alt2(message.curveScriptH)
        buffer.p3(message.sourceIndex)
        buffer.p2Alt1(message.endTime)
    }

    internal fun writeSoundArea(buffer: JagByteBuf, message: SoundAreaV2) {
        buffer.p2Alt3(message.id)
        buffer.p1(message.delay)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p1Alt3(message.loops)
        buffer.p1(message.range)
        buffer.p1(message.dropOffRange)
    }

    internal fun writeScriptedProjChange(buffer: JagByteBuf, message: ScriptedProjChange) {
        buffer.p3Alt3(message.targetIndex)
        buffer.p2(message.targetOffsetX)
        buffer.p2Alt1(message.targetOffsetZ)
        buffer.p4Alt2(message.targetCoord.packed)
        buffer.p2Alt1(message.targetHeight)
        buffer.p2Alt1(message.freezeDuration)
        buffer.p2Alt1(message.slot)
        buffer.p1Alt1(if (message.deleteOnFreezeEnd) 1 else 0)
    }

    internal fun writeLocDel(buffer: JagByteBuf, message: LocDel) {
        buffer.p1(message.locPropertiesPacked)
        buffer.p1Alt3(message.coordInZonePacked)
    }

    internal fun writeObjAdd(buffer: JagByteBuf, message: ObjAddV3) {
        buffer.p2Alt3(message.timeUntilDespawn)
        buffer.p1Alt1(message.ownershipType)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2Alt1(message.timeUntilPublic)
        buffer.p1Alt2(message.opFlags.toInt())
        buffer.p1(if (message.neverBecomesPublic) 1 else 0)
        buffer.p4(message.quantity)
        buffer.p2Alt2(message.id)
    }

    internal fun writeObjDel(buffer: JagByteBuf, message: ObjDelV3) {
        buffer.p1Alt2(message.coordInZonePacked)
        buffer.p2(message.id)
        buffer.p4Alt3(message.quantity)
    }
}

/** LOC_ADD_CHANGE_V4 as a top-level packet (same payload as zone index 3). */
public class AndroidLocAddChangeV3Encoder : MessageEncoder<LocAddChangeV4> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_ADD_CHANGE_V4

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocAddChangeV4) {
        AndroidZoneProts.writeLocAddChangeV3(buffer, message)
    }
}

/** LOC_ADD_CHANGE_V3 as a top-level packet. */
public class AndroidLocAddChangeV2Encoder : MessageEncoder<LocAddChangeV3> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_ADD_CHANGE_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocAddChangeV3) {
        AndroidZoneProts.writeLocAddChange(buffer, message)
    }
}

/** LOC_DEL as a top-level packet. */
public class AndroidLocDelEncoder : MessageEncoder<LocDel> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_DEL

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocDel) {
        AndroidZoneProts.writeLocDel(buffer, message)
    }
}

/** MAP_ANIM as a top-level packet. */
public class AndroidMapAnimEncoder : MessageEncoder<MapAnim> {
    override val prot: ServerProt = AndroidGameServerProt.MAP_ANIM

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MapAnim) {
        AndroidZoneProts.writeMapAnim(buffer, message)
    }
}

/** LOC_ANIM as a top-level packet. */
public class AndroidLocAnimEncoder : MessageEncoder<LocAnim> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_ANIM

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocAnim) {
        AndroidZoneProts.writeLocAnim(buffer, message)
    }
}

/** SOUND_AREA_V2 as a top-level packet. */
public class AndroidSoundAreaEncoder : MessageEncoder<SoundAreaV2> {
    override val prot: ServerProt = AndroidGameServerProt.SOUND_AREA_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: SoundAreaV2) {
        AndroidZoneProts.writeSoundArea(buffer, message)
    }
}
