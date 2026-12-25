package net.rsprot.protocol.android

import net.rsprot.protocol.game.incoming.codec.clan.AffinedClanSettingsAddBannedFromChannelDecoder
import net.rsprot.protocol.game.incoming.codec.clan.ClanChannelKickUserDecoder
import net.rsprot.protocol.game.incoming.buttons.IfScriptTrigger
import net.rsprot.protocol.game.incoming.misc.user.IfCrmViewOp
import net.rsprot.protocol.game.incoming.codec.clan.AffinedClanSettingsSetMutedFromChannelDecoder
import com.github.michaelbull.logging.InlineLogger
import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.internal.game.outgoing.info.CoordGrid
import net.rsprot.protocol.message.IncomingMessage
import net.rsprot.protocol.message.codec.MessageDecoder
import net.rsprot.protocol.util.CombinedId
import net.rsprot.protocol.game.incoming.buttons.If1Button
import net.rsprot.protocol.game.incoming.buttons.IfButtonD
import net.rsprot.protocol.game.incoming.buttons.IfButtonT
import net.rsprot.protocol.game.incoming.buttons.IfSubOp
import net.rsprot.protocol.game.incoming.clan.ClanChannelFullRequest
import net.rsprot.protocol.game.incoming.clan.ClanSettingsFullRequest
import net.rsprot.protocol.game.incoming.codec.buttons.If1ButtonDecoder
import net.rsprot.protocol.game.incoming.codec.buttons.IfSubOpDecoder
import net.rsprot.protocol.game.incoming.codec.clan.ClanChannelFullRequestDecoder
import net.rsprot.protocol.game.incoming.codec.clan.ClanSettingsFullRequestDecoder
import net.rsprot.protocol.game.incoming.codec.events.EventMouseClickDecoder
import net.rsprot.protocol.game.incoming.codec.events.EventMouseMoveDecoder
import net.rsprot.protocol.game.incoming.codec.events.EventMouseScrollDecoder
import net.rsprot.protocol.game.incoming.codec.events.EventNativeMouseMoveDecoder
import net.rsprot.protocol.game.incoming.codec.friendchat.FriendChatJoinLeaveDecoder
import net.rsprot.protocol.game.incoming.codec.friendchat.FriendChatKickDecoder
import net.rsprot.protocol.game.incoming.codec.misc.client.DetectModifiedClientDecoder
import net.rsprot.protocol.game.incoming.codec.misc.client.IdleDecoder
import net.rsprot.protocol.game.incoming.codec.misc.client.MapBuildCompleteDecoder
import net.rsprot.protocol.game.incoming.codec.misc.client.MembershipPromotionEligibilityDecoder
import net.rsprot.protocol.game.incoming.codec.misc.client.RSevenStatusDecoder
import net.rsprot.protocol.game.incoming.codec.misc.client.SoundJingleEndDecoder
import net.rsprot.protocol.game.incoming.codec.misc.client.WindowStatusDecoder
import net.rsprot.protocol.game.incoming.codec.misc.user.CloseModalDecoder
import net.rsprot.protocol.game.incoming.codec.misc.user.ExitFreecamDecoder
import net.rsprot.protocol.game.incoming.codec.misc.user.SendSnapshotDecoder
import net.rsprot.protocol.game.incoming.codec.misc.user.SetChatFilterSettingsDecoder
import net.rsprot.protocol.game.incoming.codec.resumed.ResumePCountDialogDecoder
import net.rsprot.protocol.game.incoming.codec.resumed.ResumePLongDialogDecoder
import net.rsprot.protocol.game.incoming.codec.resumed.ResumePNameDialogDecoder
import net.rsprot.protocol.game.incoming.codec.resumed.ResumePObjDialogDecoder
import net.rsprot.protocol.game.incoming.codec.resumed.ResumePStringDialogDecoder
import net.rsprot.protocol.game.incoming.codec.social.FriendListAddDecoder
import net.rsprot.protocol.game.incoming.codec.social.FriendListDelDecoder
import net.rsprot.protocol.game.incoming.codec.social.IgnoreListAddDecoder
import net.rsprot.protocol.game.incoming.codec.social.IgnoreListDelDecoder
import net.rsprot.protocol.game.incoming.events.EventCameraPosition
import net.rsprot.protocol.game.incoming.events.EventKeyboard
import net.rsprot.protocol.game.incoming.events.EventMouseClick
import net.rsprot.protocol.game.incoming.events.EventNativeMouseClickV2
import net.rsprot.protocol.game.incoming.events.EventMouseMove
import net.rsprot.protocol.game.incoming.events.EventMouseScroll
import net.rsprot.protocol.game.incoming.events.EventNativeMouseMove
import net.rsprot.protocol.game.incoming.friendchat.FriendChatJoinLeave
import net.rsprot.protocol.game.incoming.friendchat.FriendChatKick
import net.rsprot.protocol.game.incoming.friendchat.FriendChatSetRank
import net.rsprot.protocol.game.incoming.misc.client.ConnectionTelemetry
import net.rsprot.protocol.game.incoming.misc.client.DetectModifiedClient
import net.rsprot.protocol.game.incoming.misc.client.Idle
import net.rsprot.protocol.game.incoming.misc.client.MapBuildComplete
import net.rsprot.protocol.game.incoming.misc.client.MembershipPromotionEligibility
import net.rsprot.protocol.game.incoming.misc.client.RSevenStatus
import net.rsprot.protocol.game.incoming.misc.client.SendPingReply
import net.rsprot.protocol.game.incoming.misc.client.SoundJingleEnd
import net.rsprot.protocol.game.incoming.misc.client.WindowStatus
import net.rsprot.protocol.game.incoming.misc.user.BugReport
import net.rsprot.protocol.game.incoming.misc.user.ClickWorldMap
import net.rsprot.protocol.game.incoming.misc.user.CloseModal
import net.rsprot.protocol.game.incoming.misc.user.ExitFreecam
import net.rsprot.protocol.game.incoming.misc.user.MoveGameClick
import net.rsprot.protocol.game.incoming.misc.user.SendSnapshot
import net.rsprot.protocol.game.incoming.misc.user.SetChatFilterSettings
import net.rsprot.protocol.game.incoming.misc.user.SetHeading
import net.rsprot.protocol.game.incoming.misc.user.Teleport
import net.rsprot.protocol.game.incoming.npcs.ExamineNpc
import net.rsprot.protocol.game.incoming.players.OpPlayer
import net.rsprot.protocol.game.incoming.players.OpPlayerTV2
import net.rsprot.protocol.game.incoming.resumed.ResumePCountDialog
import net.rsprot.protocol.game.incoming.resumed.ResumePLongDialog
import net.rsprot.protocol.game.incoming.resumed.ResumePNameDialog
import net.rsprot.protocol.game.incoming.resumed.ResumePObjDialog
import net.rsprot.protocol.game.incoming.resumed.ResumePStringDialog
import net.rsprot.protocol.game.incoming.social.FriendListAdd
import net.rsprot.protocol.game.incoming.social.FriendListDel
import net.rsprot.protocol.game.incoming.social.IgnoreListAdd
import net.rsprot.protocol.game.incoming.social.IgnoreListDel
import net.rsprot.protocol.game.incoming.worldentities.OpWorldEntity
import net.rsprot.protocol.game.incoming.worldentities.OpWorldEntity6

// Client prots identified from their 243.2 senders (calls to the packet constructor 0x7b8108). "As desktop" ones delegate to RSProt's
// desktop decoder; the others follow the sender's write order.

private typealias P = AndroidGameClientProt

/** Decoders that read exactly like desktop (field order and transforms checked against the sender). */
internal fun androidDesktopLayoutDecoders(): List<BoundDecoder> =
    listOf(
        bound(AndroidDelegatingDecoder(P.WINDOW_STATUS, WindowStatusDecoder())),
        bound(AndroidDelegatingDecoder(P.AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL, AffinedClanSettingsSetMutedFromChannelDecoder())),
        bound(AndroidDelegatingDecoder(P.AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL, AffinedClanSettingsAddBannedFromChannelDecoder())),
        bound(AndroidDelegatingDecoder(P.CLANCHANNEL_KICKUSER, ClanChannelKickUserDecoder())),
        bound(AndroidDelegatingDecoder(P.EVENT_MOUSE_MOVE, EventMouseMoveDecoder())),
        bound(AndroidDelegatingDecoder(P.EVENT_NATIVE_MOUSE_MOVE, EventNativeMouseMoveDecoder())),
        bound(AndroidDelegatingDecoder(P.EVENT_MOUSE_CLICK, EventMouseClickDecoder())),
        bound(AndroidDelegatingDecoder(P.EVENT_MOUSE_SCROLL, EventMouseScrollDecoder())),
        bound(AndroidDelegatingDecoder(P.CLOSE_MODAL, CloseModalDecoder())),
        bound(AndroidDelegatingDecoder(P.MAP_BUILD_COMPLETE, MapBuildCompleteDecoder())),
        bound(AndroidDelegatingDecoder(P.IDLE, IdleDecoder())),
        bound(AndroidDelegatingDecoder(P.EXIT_FREECAM, ExitFreecamDecoder())),
        bound(AndroidDelegatingDecoder(P.DETECT_MODIFIED_CLIENT, DetectModifiedClientDecoder())),
        bound(AndroidDelegatingDecoder(P.RSEVEN_STATUS, RSevenStatusDecoder())),
        bound(AndroidDelegatingDecoder(P.MEMBERSHIP_PROMOTION_ELIGIBILITY, MembershipPromotionEligibilityDecoder())),
        bound(AndroidDelegatingDecoder(P.FRIENDLIST_ADD, FriendListAddDecoder())),
        bound(AndroidDelegatingDecoder(P.IGNORELIST_ADD, IgnoreListAddDecoder())),
        bound(AndroidDelegatingDecoder(P.FRIENDLIST_DEL, FriendListDelDecoder())),
        bound(AndroidDelegatingDecoder(P.IGNORELIST_DEL, IgnoreListDelDecoder())),
        bound(AndroidDelegatingDecoder(P.FRIENDCHAT_JOIN_LEAVE, FriendChatJoinLeaveDecoder())),
        bound(AndroidDelegatingDecoder(P.FRIENDCHAT_KICK, FriendChatKickDecoder())),
        bound(AndroidDelegatingDecoder(P.SET_CHATFILTERSETTINGS, SetChatFilterSettingsDecoder())),
        bound(AndroidDelegatingDecoder(P.SEND_SNAPSHOT, SendSnapshotDecoder())),
        bound(AndroidDelegatingDecoder(P.CLANCHANNEL_FULL_REQUEST, ClanChannelFullRequestDecoder())),
        bound(AndroidDelegatingDecoder(P.CLANSETTINGS_FULL_REQUEST, ClanSettingsFullRequestDecoder())),
        bound(AndroidDelegatingDecoder(P.RESUME_P_COUNTDIALOG, ResumePCountDialogDecoder())),
        bound(AndroidDelegatingDecoder(P.RESUME_P_OBJDIALOG, ResumePObjDialogDecoder())),
        bound(AndroidDelegatingDecoder(P.RESUME_P_NAMEDIALOG, ResumePNameDialogDecoder())),
        bound(AndroidDelegatingDecoder(P.RESUME_P_STRINGDIALOG, ResumePStringDialogDecoder())),
        bound(AndroidDelegatingDecoder(P.RESUME_P_LONGDIALOG, ResumePLongDialogDecoder())),
        bound(AndroidDelegatingDecoder(P.IF_BUTTON, If1ButtonDecoder())),
        bound(AndroidDelegatingDecoder(P.IF_SUBOP, IfSubOpDecoder())),
        bound(AndroidDelegatingDecoder(P.HISCORE_REQUEST, net.rsprot.protocol.game.incoming.codec.misc.user.HiscoreRequestDecoder())),
        bound(AndroidDelegatingDecoder(P.SOUND_JINGLEEND, SoundJingleEndDecoder())),
    )

/** A decoder with the message class it produces (the repository keys consumers by class). */
public class BoundDecoder(
    public val messageClass: Class<out IncomingMessage>,
    public val decoder: MessageDecoder<*>,
)

private inline fun <reified T : IncomingMessage> bound(decoder: MessageDecoder<T>): BoundDecoder =
    BoundDecoder(T::class.java, decoder)

private class Dec<T : IncomingMessage>(
    override val prot: ClientProt,
    private val read: (JagByteBuf) -> T,
) : MessageDecoder<T> {
    override fun decode(buffer: JagByteBuf): T {
        val message = read(buffer)
        val left = buffer.readableBytes()
        if (left > 0) {
            // A layout mismatch would otherwise disconnect the client (unread payload is fatal).
            logger.warn { "Android ${prot} decoder left $left bytes unread; skipped" }
            buffer.buffer.skipBytes(left)
        }
        return message
    }

    private companion object {
        private val logger = InlineLogger()
    }
}

private inline fun <reified T : IncomingMessage> bound(
    prot: ClientProt,
    noinline read: (JagByteBuf) -> T,
): BoundDecoder = BoundDecoder(T::class.java, Dec(prot, read))

/** Decoders with Android-specific layouts, in the 243.2 sender's write order. */
internal fun androidCustomDecoders(): List<BoundDecoder> =
    listOf(
        // Args by the signature string as desktop (zigzag varints), kept raw for IfScriptTrigger.decode.
        bound(P.IF_SCRIPT_TRIGGER) { b ->
            val combinedId = b.g4Alt2()
            val crc = b.g4Alt3()
            val obj = b.g2Alt1()
            val sub = b.g2Alt1()
            val args = b.buffer.copy()
            b.buffer.readerIndex(b.buffer.writerIndex())
            IfScriptTrigger(CombinedId(combinedId), sub, obj, crc, args)
        },
        bound(P.IF_CRMVIEW_OP) { b ->
            val behaviour3 = b.g4()
            val sub = b.g2Alt3()
            val behaviour1 = b.g4Alt3()
            val combinedId = b.g4Alt2()
            val behaviour2 = b.g4Alt1()
            val serverTarget = b.g4()
            IfCrmViewOp(serverTarget, CombinedId(combinedId), sub, behaviour1, behaviour2, behaviour3)
        },
        // 7 x g2 like desktop, minus desktop's zero checks.
        bound(P.CONNECTION_TELEMETRY) { b ->
            val lost = b.g2()
            val login = b.g2()
            b.g2()
            val state = b.g2()
            b.g2()
            val count = b.g2()
            b.g2()
            ConnectionTelemetry(lost, login, state, count)
        },
        // packed = time << 1 | right click.
        bound(P.EVENT_NATIVE_MOUSE_CLICK_V2) { b ->
            val code = b.g1Alt1()
            val y = b.g2()
            val packed = b.g2()
            val x = b.g2Alt2()
            EventNativeMouseClickV2(packed ushr 1, code, packed and 1 != 0, x, y)
        },
        bound(P.EVENT_KEYBOARD) { b ->
            val count = b.readableBytes() / 4
            val keys = ByteArray(count)
            var last = -1
            for (i in 0..<count) {
                val delta = b.g3Alt2()
                keys[i] = b.g1Alt2().toByte()
                if (i == 0) last = delta
            }
            EventKeyboard(last, EventKeyboard.KeySequence(keys))
        },
        // RSProt's angleX is the pitch, angleY the yaw.
        bound(P.EVENT_CAMERA_POSITION) { b ->
            val yaw = b.g2()
            val pitch = b.g2Alt2()
            EventCameraPosition(pitch, yaw)
        },
        bound(P.SEND_PING_REPLY) { b ->
            val v1 = b.g4Alt1()
            val v2 = b.g4()
            val gc = b.g1()
            val fps = b.g1()
            SendPingReply(fps, gc, v1, v2)
        },
        bound(P.CLICKWORLDMAP) { b -> ClickWorldMap(CoordGrid(b.g4Alt3())) },
        bound(P.TELEPORT) { b ->
            val level = b.g1Alt3()
            val z = b.g2Alt1()
            val oculusSyncValue = b.g4()
            val x = b.g2()
            Teleport(oculusSyncValue, x, z, level)
        },
        // Then the desktop minimap tail (skipped); decoded as MoveGameClick so minimap walking uses the same path.
        bound(P.MOVE_MINIMAPCLICK) { b ->
            val x = b.g2()
            val z = b.g2Alt2()
            val key = b.g1Alt3()
            b.buffer.skipBytes(b.readableBytes())
            MoveGameClick(x, z, key)
        },
        bound(P.FRIENDCHAT_SETRANK) { b ->
            val rank = b.g1Alt3()
            FriendChatSetRank(b.gjstr(), rank)
        },
        bound(P.BUG_REPORT) { b ->
            val description = b.gjstr()
            val instructions = b.gjstr()
            BugReport(b.g1Alt1(), description, instructions)
        },
        bound(P.IF_BUTTONT) { b ->
            val selSub = b.g2Alt2()
            val selObj = b.g2()
            val sel = b.g4()
            val targetObj = b.g2()
            val targetSub = b.g2Alt2()
            val target = b.g4Alt3()
            IfButtonT(CombinedId(sel), selSub, selObj, CombinedId(target), targetSub, targetObj)
        },
        bound(P.IF_BUTTOND) { b ->
            val targetSub = b.g2Alt1()
            val targetObj = b.g2Alt2()
            val target = b.g4Alt2()
            val sel = b.g4Alt3()
            val selObj = b.g2Alt2()
            val selSub = b.g2Alt2()
            IfButtonD(CombinedId(sel), selSub, selObj, CombinedId(target), targetSub, targetObj)
        },
        bound(P.OPPLAYERT_V2) { b ->
            val ctrl = b.g1Alt1() == 1
            val selObj = b.g2Alt2()
            val selSub = b.g2Alt3()
            val sel = b.g4Alt2()
            val index = b.g2()
            OpPlayerTV2(index, ctrl, CombinedId(sel), selSub, selObj)
        },
        bound(P.EXAMINE_NPC) { b -> ExamineNpc(b.g2Alt3()) },
        bound(P.EXAMINE_OBJ_V2) { b ->
            val id = b.g2Alt3()
            val z = b.g2Alt3()
            val x = b.g2Alt1()
            net.rsprot.protocol.game.incoming.objs.ExamineObjV2(id, x, z)
        },
        bound(P.EXAMINE_LOC) { b -> net.rsprot.protocol.game.incoming.locs.ExamineLoc(b.g2()) },
        bound(P.EXAMINE_LOC_V2) { b -> net.rsprot.protocol.game.incoming.locs.ExamineLocV2(b.g3Alt2()) },
        bound(P.OPWORLDENTITY6) { b -> OpWorldEntity6(b.g2Alt2()) },
        bound(P.SET_HEADING) { b -> SetHeading(b.g1()) },
    ) +
        ANDROID_OPPLAYER.map { (prot, op, spec) ->
            bound(prot) { b ->
                val f = b.readFields(spec)
                OpPlayer(f.getValue("index"), f.getValue("ctrl") == 1, op)
            }
        } +
        ANDROID_OPWORLDENTITY.map { (prot, op, spec) ->
            bound(prot) { b ->
                val f = b.readFields(spec)
                OpWorldEntity(f.getValue("index"), f.getValue("ctrl") == 1, op)
            }
        }

internal val ANDROID_OPPLAYER: List<Triple<AndroidGameClientProt, Int, String>> =
    listOf(
        Triple(P.OPPLAYER1, 1, "index:p2 ctrl:p1a1"),
        Triple(P.OPPLAYER2, 2, "index:p2 ctrl:p1a3"),
        Triple(P.OPPLAYER3, 3, "index:p2a3 ctrl:p1a1"),
        Triple(P.OPPLAYER4, 4, "index:p2a3 ctrl:p1a1"),
        Triple(P.OPPLAYER5, 5, "ctrl:p1 index:p2a1"),
        Triple(P.OPPLAYER6, 6, "index:p2a2 ctrl:p1"),
        Triple(P.OPPLAYER7, 7, "ctrl:p1a2 index:p2a3"),
        Triple(P.OPPLAYER8, 8, "ctrl:p1a3 index:p2"),
    )

internal val ANDROID_OPWORLDENTITY: List<Triple<AndroidGameClientProt, Int, String>> =
    listOf(
        Triple(P.OPWORLDENTITY1, 1, "index:p2a2 ctrl:p1"),
        Triple(P.OPWORLDENTITY2, 2, "index:p2 ctrl:p1a3"),
        Triple(P.OPWORLDENTITY3, 3, "index:p2 ctrl:p1a2"),
        Triple(P.OPWORLDENTITY4, 4, "ctrl:p1a1 index:p2"),
        Triple(P.OPWORLDENTITY5, 5, "ctrl:p1 index:p2"),
    )
