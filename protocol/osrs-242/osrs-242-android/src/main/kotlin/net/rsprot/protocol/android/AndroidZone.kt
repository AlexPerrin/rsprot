package net.rsprot.protocol.android

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.cipher.StreamCipher
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.ServerProtCategory
import net.rsprot.protocol.game.outgoing.GameServerProtCategory
import net.rsprot.protocol.game.outgoing.zone.header.UpdateZoneFullFollows
import net.rsprot.protocol.game.outgoing.zone.header.UpdateZonePartialFollows
import net.rsprot.protocol.game.outgoing.zone.payload.LocAddChangeV2
import net.rsprot.protocol.game.outgoing.zone.payload.LocAddChangeV3
import net.rsprot.protocol.game.outgoing.zone.payload.LocDel
import net.rsprot.protocol.game.outgoing.zone.payload.ObjAdd
import net.rsprot.protocol.game.outgoing.zone.payload.ObjDel
import net.rsprot.protocol.game.outgoing.zone.payload.LocAnim
import net.rsprot.protocol.game.outgoing.zone.payload.LocMerge
import net.rsprot.protocol.game.outgoing.zone.payload.MapAnim
import net.rsprot.protocol.game.outgoing.zone.payload.MapProjAnimV2
import net.rsprot.protocol.game.outgoing.zone.payload.ObjCount
import net.rsprot.protocol.game.outgoing.zone.payload.ObjCustomise
import net.rsprot.protocol.game.outgoing.zone.payload.ObjEnabledOps
import net.rsprot.protocol.game.outgoing.zone.payload.ObjUncustomise
import net.rsprot.protocol.game.outgoing.zone.payload.ScriptedProjAdd
import net.rsprot.protocol.game.outgoing.zone.payload.ScriptedProjChange
import net.rsprot.protocol.game.outgoing.zone.payload.SoundArea
import net.rsprot.protocol.message.OutgoingGameMessage
import net.rsprot.protocol.message.ZoneProt
import net.rsprot.protocol.message.codec.MessageEncoder

// Zone packets. The client keeps a zone base (x, z in build-area tiles, level) set by the
// UPDATE_ZONE_* headers; zone prots carry a packed coord-in-zone (x << 4 | z). Zone prots are
// handled by one function (242 Ghidra 0x574a70) switching on an Android-specific index, which is
// also the sub-opcode inside UPDATE_ZONE_PARTIAL_ENCLOSED (see [AndroidZoneProts]).

public class AndroidUpdateZonePartialFollowsEncoder : MessageEncoder<UpdateZonePartialFollows> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_ZONE_PARTIAL_FOLLOWS

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateZonePartialFollows) {
        buffer.p1Alt1(message.zoneZ)
        buffer.p1(message.zoneX)
        buffer.p1Alt2(message.level)
    }
}

/** Clears the zone's objs/locs changes first. */
public class AndroidUpdateZoneFullFollowsEncoder : MessageEncoder<UpdateZoneFullFollows> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_ZONE_FULL_FOLLOWS

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateZoneFullFollows) {
        buffer.p1Alt2(message.zoneZ)
        buffer.p1Alt2(message.level)
        buffer.p1Alt3(message.zoneX)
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

    override fun toString(): String =
        "AndroidUpdateZonePartialEnclosed(zoneX=$zoneX, zoneZ=$zoneZ, level=$level, payload=${payload.size} bytes)"
}

public class AndroidUpdateZonePartialEnclosedEncoder : MessageEncoder<AndroidUpdateZonePartialEnclosed> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: AndroidUpdateZonePartialEnclosed) {
        buffer.p1Alt2(message.level)
        buffer.p1Alt3(message.zoneZ)
        buffer.p1Alt3(message.zoneX)
        buffer.buffer.writeBytes(message.payload)
    }
}

/** Zone prot payloads with their Android index, for UPDATE_ZONE_PARTIAL_ENCLOSED. */
public object AndroidZoneProts {
    public const val LOC_MERGE: Int = 0
    public const val MAP_ANIM: Int = 1
    public const val SCRIPTEDPROJ_CHANGE: Int = 2
    public const val OBJ_CUSTOMISE: Int = 3
    public const val LOC_ANIM: Int = 4
    public const val OBJ_DEL: Int = 5
    public const val LOC_ADD_CHANGE_V3: Int = 6
    public const val OBJ_ENABLED_OPS: Int = 7
    public const val LOC_DEL: Int = 8
    public const val SOUND_AREA: Int = 9
    public const val OBJ_COUNT: Int = 10
    public const val MAP_PROJANIM_V2: Int = 11
    public const val OBJ_UNCUSTOMISE: Int = 12
    public const val OBJ_ADD: Int = 13
    public const val LOC_ADD_CHANGE_V2: Int = 14
    public const val SCRIPTEDPROJ_ADD: Int = 15

    /** Writes [message]'s Android index and payload; false if it is not a known zone prot. */
    public fun write(buf: JagByteBuf, message: ZoneProt): Boolean {
        when (message) {
            is MapAnim -> { buf.p1(MAP_ANIM); writeMapAnim(buf, message) }
            is LocAddChangeV2 -> { buf.p1(LOC_ADD_CHANGE_V2); writeLocAddChange(buf, message) }
            is LocAddChangeV3 -> { buf.p1(LOC_ADD_CHANGE_V3); writeLocAddChangeV3(buf, message) }
            is LocAnim -> { buf.p1(LOC_ANIM); writeLocAnim(buf, message) }
            is ObjEnabledOps -> { buf.p1(OBJ_ENABLED_OPS); writeObjEnabledOps(buf, message) }
            is ObjUncustomise -> { buf.p1(OBJ_UNCUSTOMISE); writeObjUncustomise(buf, message) }
            is ObjDel -> { buf.p1(OBJ_DEL); writeObjDel(buf, message) }
            is MapProjAnimV2 -> { buf.p1(MAP_PROJANIM_V2); writeMapProjAnim(buf, message) }
            is ObjCustomise -> { buf.p1(OBJ_CUSTOMISE); writeObjCustomise(buf, message) }
            is ObjCount -> { buf.p1(OBJ_COUNT); writeObjCount(buf, message) }
            is LocMerge -> { buf.p1(LOC_MERGE); writeLocMerge(buf, message) }
            is LocDel -> { buf.p1(LOC_DEL); writeLocDel(buf, message) }
            is ObjAdd -> { buf.p1(OBJ_ADD); writeObjAdd(buf, message) }
            is ScriptedProjAdd -> { buf.p1(SCRIPTEDPROJ_ADD); writeScriptedProjAdd(buf, message) }
            is SoundArea -> { buf.p1(SOUND_AREA); writeSoundArea(buf, message) }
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

    internal fun writeLocAddChange(buffer: JagByteBuf, message: LocAddChangeV2) {
        buffer.p2Alt2(message.id)
        buffer.p1Alt1(message.locPropertiesPacked)
        val ops = message.ops
        buffer.p1Alt2(ops?.size ?: 0)
        if (ops != null) {
            for ((key, value) in ops) {
                buffer.p1Alt1(key.toInt() - 1)
                buffer.pjstr(value)
            }
        }
        buffer.p1Alt2(message.opFlags.toInt())
        buffer.p1Alt3(message.coordInZonePacked)
    }

    internal fun writeLocAddChangeV3(buffer: JagByteBuf, message: LocAddChangeV3) {
        buffer.p1Alt3(message.locPropertiesPacked)
        buffer.p1Alt1(message.opFlags.toInt())
        val ops = message.ops
        buffer.p1Alt3(ops?.size ?: 0)
        if (ops != null) {
            for ((key, value) in ops) {
                buffer.p1Alt2(key.toInt() - 1)
                buffer.pjstr(value)
            }
        }
        buffer.p3Alt1(message.id)
        buffer.p1(message.coordInZonePacked)
    }

    internal fun writeMapAnim(buffer: JagByteBuf, message: MapAnim) {
        buffer.p1(message.height)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2(message.id)
        buffer.p2Alt2(message.delay)
    }

    internal fun writeLocAnim(buffer: JagByteBuf, message: LocAnim) {
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p1(message.locPropertiesPacked)
        buffer.p2Alt1(message.id)
    }

    internal fun writeObjEnabledOps(buffer: JagByteBuf, message: ObjEnabledOps) {
        buffer.p2(message.id)
        buffer.p1(message.coordInZonePacked)
        buffer.p1Alt3(message.opFlags.toInt())
    }

    internal fun writeObjUncustomise(buffer: JagByteBuf, message: ObjUncustomise) {
        buffer.p1Alt2(message.coordInZonePacked)
        buffer.p4Alt1(message.quantity)
        buffer.p2Alt2(message.id)
    }

    internal fun writeMapProjAnim(buffer: JagByteBuf, message: MapProjAnimV2) {
        buffer.p3Alt1(message.sourceIndex)
        buffer.p1(message.coordInZonePacked)
        buffer.p2Alt2(message.endHeight)
        buffer.p3Alt2(message.targetIndex)
        buffer.p2Alt2(message.id)
        buffer.p2Alt3(message.endTime)
        buffer.p4(message.end.packed)
        buffer.p2Alt2(message.startHeight)
        buffer.p2Alt2(message.progress)
        buffer.p1Alt1(message.angle)
        buffer.p2Alt1(message.startTime)
    }

    /** Model/recol/retex roles follow the client's argument slots. */
    internal fun writeObjCustomise(buffer: JagByteBuf, message: ObjCustomise) {
        buffer.p4Alt3(message.quantity)
        buffer.p2(message.model)
        buffer.p2Alt2(message.id)
        buffer.p2Alt1(message.recol)
        buffer.p2Alt1(message.retexIndex)
        buffer.p2Alt3(message.recolIndex)
        buffer.p2Alt3(message.retex)
        buffer.p1Alt3(message.coordInZonePacked)
    }

    internal fun writeObjCount(buffer: JagByteBuf, message: ObjCount) {
        buffer.p4(message.oldQuantity)
        buffer.p1(message.coordInZonePacked)
        buffer.p4Alt3(message.newQuantity)
        buffer.p2Alt3(message.id)
    }

    /** The Android client skips the payload, so the desktop layout is used. */
    internal fun writeLocMerge(buffer: JagByteBuf, message: LocMerge) {
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p1(message.maxZ)
        buffer.p2(message.end)
        buffer.p1Alt1(message.minX)
        buffer.p1Alt3(message.locPropertiesPacked)
        buffer.p2Alt1(message.index)
        buffer.p2Alt3(message.start)
        buffer.p1Alt3(message.maxX)
        buffer.p2Alt3(message.id)
        buffer.p1Alt1(message.minZ)
    }

    internal fun writeScriptedProjAdd(buffer: JagByteBuf, message: ScriptedProjAdd) {
        buffer.p2Alt1(message.endTime)
        buffer.p2Alt2(message.targetOffsetX)
        buffer.p2Alt1(message.targetOffsetZ)
        buffer.p2(message.sourceOffsetZ)
        buffer.p2Alt2(message.curveScriptH)
        buffer.p2Alt1(message.sourceOffsetX)
        buffer.p3(message.targetIndex)
        buffer.p2Alt2(message.targetHeight)
        buffer.p2Alt3(message.slot)
        buffer.p4Alt3(message.targetCoord.packed)
        buffer.p3(message.sourceIndex)
        buffer.p2Alt1(message.sourceHeight)
        buffer.p1(message.coordInZonePacked)
        buffer.p2Alt3(message.startTime)
        buffer.p2(message.curveScriptT)
        buffer.p2Alt2(message.curveScriptA)
        buffer.p2Alt1(message.id)
    }

    internal fun writeSoundArea(buffer: JagByteBuf, message: SoundArea) {
        buffer.p1Alt1(message.loops)
        buffer.p1(message.dropOffRange)
        buffer.p1(message.delay)
        buffer.p2(message.id)
        buffer.p1(message.range)
        buffer.p1(message.coordInZonePacked)
    }

    internal fun writeScriptedProjChange(buffer: JagByteBuf, message: ScriptedProjChange) {
        buffer.p3(message.targetIndex)
        buffer.p2Alt2(message.targetOffsetZ)
        buffer.p2Alt1(message.targetHeight)
        buffer.p2Alt1(message.slot)
        buffer.p2(message.targetOffsetX)
        buffer.p2(message.freezeDuration)
        buffer.p4Alt2(message.targetCoord.packed)
        buffer.p1Alt3(if (message.deleteOnFreezeEnd) 1 else 0)
    }

    internal fun writeLocDel(buffer: JagByteBuf, message: LocDel) {
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p1Alt2(message.locPropertiesPacked)
    }

    internal fun writeObjAdd(buffer: JagByteBuf, message: ObjAdd) {
        buffer.p1Alt1(message.opFlags.toInt())
        buffer.p2Alt2(message.timeUntilPublic)
        buffer.p2Alt2(message.timeUntilDespawn)
        buffer.p1Alt2(if (message.neverBecomesPublic) 1 else 0)
        buffer.p2(message.id)
        buffer.p1(message.coordInZonePacked)
        buffer.p1Alt1(message.ownershipType)
        buffer.p4Alt1(message.quantity)
    }

    internal fun writeObjDel(buffer: JagByteBuf, message: ObjDel) {
        buffer.p2Alt1(message.id)
        buffer.p1(message.coordInZonePacked)
        buffer.p4Alt2(message.quantity)
    }
}

/** LOC_ADD_CHANGE_V3 as a top-level packet (same payload as zone index 6). */
public class AndroidLocAddChangeV3Encoder : MessageEncoder<LocAddChangeV3> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_ADD_CHANGE_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocAddChangeV3) {
        AndroidZoneProts.writeLocAddChangeV3(buffer, message)
    }
}

/** LOC_ADD_CHANGE_V2 as a top-level packet. */
public class AndroidLocAddChangeV2Encoder : MessageEncoder<LocAddChangeV2> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_ADD_CHANGE_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocAddChangeV2) {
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

/** SOUND_AREA as a top-level packet. */
public class AndroidSoundAreaEncoder : MessageEncoder<SoundArea> {
    override val prot: ServerProt = AndroidGameServerProt.SOUND_AREA

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: SoundArea) {
        AndroidZoneProts.writeSoundArea(buffer, message)
    }
}

/** LOC_MERGE as a top-level packet. */
public class AndroidLocMergeEncoder : MessageEncoder<LocMerge> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_MERGE

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocMerge) {
        AndroidZoneProts.writeLocMerge(buffer, message)
    }
}
