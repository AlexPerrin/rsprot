package net.rsprot.protocol.android

import net.rsprot.protocol.game.outgoing.sound.MidiSwap
import net.rsprot.protocol.game.outgoing.codec.misc.client.UrlOpenEncoder
import net.rsprot.protocol.game.outgoing.misc.client.UrlOpen
import net.rsprot.protocol.game.outgoing.clan.ClanChannelDelta
import net.rsprot.protocol.game.outgoing.clan.ClanChannelFull
import net.rsprot.protocol.game.outgoing.clan.ClanSettingsDelta
import net.rsprot.protocol.game.outgoing.clan.ClanSettingsFull
import net.rsprot.protocol.game.outgoing.codec.clan.ClanChannelDeltaEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.ClanChannelFullEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.ClanSettingsDeltaEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.ClanSettingsFullEncoder
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprot.compression.provider.HuffmanCodecProvider
import net.rsprot.crypto.cipher.StreamCipher
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.message.codec.MessageEncoder
import net.rsprot.protocol.util.pCombinedId
import net.rsprot.protocol.util.pCombinedIdAlt1
import net.rsprot.protocol.util.pCombinedIdAlt2
import net.rsprot.protocol.util.pCombinedIdAlt3
import net.rsprot.protocol.game.outgoing.camera.CamLookAtCycles
import net.rsprot.protocol.game.outgoing.camera.CamLookAtV3
import net.rsprot.protocol.game.outgoing.camera.CamMode
import net.rsprot.protocol.game.outgoing.camera.CamMoveToArcV3
import net.rsprot.protocol.game.outgoing.camera.CamMoveToCyclesV3
import net.rsprot.protocol.game.outgoing.camera.CamMoveToV3
import net.rsprot.protocol.game.outgoing.camera.CamReset
import net.rsprot.protocol.game.outgoing.camera.CamRotateBy
import net.rsprot.protocol.game.outgoing.camera.CamRotateTo
import net.rsprot.protocol.game.outgoing.camera.CamRotateToCoordinateV3
import net.rsprot.protocol.game.outgoing.camera.CamShake
import net.rsprot.protocol.game.outgoing.camera.CamSkybox
import net.rsprot.protocol.game.outgoing.camera.CamSmoothReset
import net.rsprot.protocol.game.outgoing.camera.CamTargetV2
import net.rsprot.protocol.game.outgoing.camera.CamTargetV3
import net.rsprot.protocol.game.outgoing.camera.CamUnlock
import net.rsprot.protocol.game.outgoing.camera.OculusSync
import net.rsprot.protocol.game.outgoing.clan.MessageClanChannel
import net.rsprot.protocol.game.outgoing.clan.MessageClanChannelSystem
import net.rsprot.protocol.game.outgoing.clan.VarClan
import net.rsprot.protocol.game.outgoing.clan.VarClanDisable
import net.rsprot.protocol.game.outgoing.clan.VarClanEnable
import net.rsprot.protocol.game.outgoing.codec.camera.CamModeEncoder
import net.rsprot.protocol.game.outgoing.codec.camera.CamResetEncoder
import net.rsprot.protocol.game.outgoing.codec.camera.CamRotateByEncoder
import net.rsprot.protocol.game.outgoing.codec.camera.CamRotateToEncoder
import net.rsprot.protocol.game.outgoing.codec.camera.CamShakeEncoder
import net.rsprot.protocol.game.outgoing.codec.camera.CamSmoothResetEncoder
import net.rsprot.protocol.game.outgoing.codec.camera.CamTargetV2Encoder
import net.rsprot.protocol.game.outgoing.codec.camera.CamUnlockEncoder
import net.rsprot.protocol.game.outgoing.codec.camera.OculusSyncEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.MessageClanChannelEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.MessageClanChannelSystemEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.VarClanDisableEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.VarClanEnableEncoder
import net.rsprot.protocol.game.outgoing.codec.clan.VarClanEncoder
import net.rsprot.protocol.game.outgoing.codec.friendchat.MessageFriendChannelEncoder
import net.rsprot.protocol.game.outgoing.codec.friendchat.UpdateFriendChatChannelFullV2Encoder
import net.rsprot.protocol.game.outgoing.codec.friendchat.UpdateFriendChatChannelSingleUserEncoder
import net.rsprot.protocol.game.outgoing.codec.group.GroupFullEncoder
import net.rsprot.protocol.game.outgoing.codec.group.GroupVarEncoder
import net.rsprot.protocol.game.outgoing.codec.group.GroupVarIntEncoder
import net.rsprot.protocol.game.outgoing.codec.group.GroupVarLongEncoder
import net.rsprot.protocol.game.outgoing.codec.inv.UpdateInvStopTransmitEncoder
import net.rsprot.protocol.game.outgoing.codec.logout.LogoutTransferEncoder
import net.rsprot.protocol.game.outgoing.codec.logout.LogoutWithReasonEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.client.HintArrowEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.client.ResetAnimsEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.client.ResetInteractionModeEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.client.SendPingEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.client.SetInteractionModeEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.client.UpdateUid192Encoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.AccountFlagsEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.ObjUnlockResetEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.ObjUnlockUpdateEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.TriggerOnDialogAbortEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.UpdateStockMarketSlotEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.UpdateStockMarketSlotV2Encoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.UpdateTradingPostEncoder
import net.rsprot.protocol.game.outgoing.codec.misc.player.UpdateTradingPostV2Encoder
import net.rsprot.protocol.game.outgoing.codec.social.FriendListLoadedEncoder
import net.rsprot.protocol.game.outgoing.codec.social.MessagePrivateEchoEncoder
import net.rsprot.protocol.game.outgoing.codec.social.MessagePrivateEncoder
import net.rsprot.protocol.game.outgoing.codec.social.UpdateFriendListEncoder
import net.rsprot.protocol.game.outgoing.codec.social.UpdateIgnoreListEncoder
import net.rsprot.protocol.game.outgoing.codec.sound.SynthSoundEncoder
import net.rsprot.protocol.game.outgoing.codec.specific.AnimSpecificEncoder
import net.rsprot.protocol.game.outgoing.codec.varp.VarpResetEncoder
import net.rsprot.protocol.game.outgoing.codec.varp.VarpSyncEncoder
import net.rsprot.protocol.game.outgoing.friendchat.MessageFriendChannel
import net.rsprot.protocol.game.outgoing.friendchat.UpdateFriendChatChannelFullV2
import net.rsprot.protocol.game.outgoing.friendchat.UpdateFriendChatChannelSingleUser
import net.rsprot.protocol.game.outgoing.group.GroupFull
import net.rsprot.protocol.game.outgoing.group.GroupVar
import net.rsprot.protocol.game.outgoing.group.GroupVarInt
import net.rsprot.protocol.game.outgoing.group.GroupVarLong
import net.rsprot.protocol.game.outgoing.interfaces.IfClearInv
import net.rsprot.protocol.game.outgoing.interfaces.IfMoveSub
import net.rsprot.protocol.game.outgoing.interfaces.IfSetAngle
import net.rsprot.protocol.game.outgoing.interfaces.IfSetColour
import net.rsprot.protocol.game.outgoing.interfaces.IfSetModelV2
import net.rsprot.protocol.game.outgoing.interfaces.IfSetObject
import net.rsprot.protocol.game.outgoing.interfaces.IfSetPlayerModelBaseColour
import net.rsprot.protocol.game.outgoing.interfaces.IfSetPlayerModelBodyType
import net.rsprot.protocol.game.outgoing.interfaces.IfSetPlayerModelObj
import net.rsprot.protocol.game.outgoing.interfaces.IfSetPlayerModelSelf
import net.rsprot.protocol.game.outgoing.interfaces.IfSetPosition
import net.rsprot.protocol.game.outgoing.interfaces.IfSetRotateSpeed
import net.rsprot.protocol.game.outgoing.interfaces.IfSetScrollPos
import net.rsprot.protocol.game.outgoing.inv.UpdateInvStopTransmit
import net.rsprot.protocol.game.outgoing.logout.LogoutTransfer
import net.rsprot.protocol.game.outgoing.logout.LogoutWithReason
import net.rsprot.protocol.game.outgoing.misc.client.HideLocOps
import net.rsprot.protocol.game.outgoing.misc.client.HideNpcOps
import net.rsprot.protocol.game.outgoing.misc.client.HideObjOps
import net.rsprot.protocol.game.outgoing.misc.client.HintArrow
import net.rsprot.protocol.game.outgoing.misc.client.MinimapToggle
import net.rsprot.protocol.game.outgoing.misc.client.ResetAnims
import net.rsprot.protocol.game.outgoing.misc.client.ResetInteractionMode
import net.rsprot.protocol.game.outgoing.misc.client.SendPing
import net.rsprot.protocol.game.outgoing.misc.client.SetInteractionMode
import net.rsprot.protocol.game.outgoing.misc.client.UpdateRebootTimerV2
import net.rsprot.protocol.game.outgoing.misc.client.UpdateUid192
import net.rsprot.protocol.game.outgoing.misc.player.AccountFlags
import net.rsprot.protocol.game.outgoing.misc.player.ChatFilterSettings
import net.rsprot.protocol.game.outgoing.misc.player.ChatFilterSettingsPrivateChat
import net.rsprot.protocol.game.outgoing.misc.player.ObjUnlockReset
import net.rsprot.protocol.game.outgoing.misc.player.ObjUnlockUpdate
import net.rsprot.protocol.game.outgoing.misc.player.SetPlayerOp
import net.rsprot.protocol.game.outgoing.misc.player.TriggerOnDialogAbort
import net.rsprot.protocol.game.outgoing.misc.player.UpdateStockMarketSlot
import net.rsprot.protocol.game.outgoing.misc.player.UpdateStockMarketSlotV2
import net.rsprot.protocol.game.outgoing.misc.player.UpdateTradingPost
import net.rsprot.protocol.game.outgoing.misc.player.UpdateTradingPostV2
import net.rsprot.protocol.game.outgoing.social.FriendListLoaded
import net.rsprot.protocol.game.outgoing.social.MessagePrivate
import net.rsprot.protocol.game.outgoing.social.MessagePrivateEcho
import net.rsprot.protocol.game.outgoing.social.UpdateFriendList
import net.rsprot.protocol.game.outgoing.social.UpdateIgnoreList
import net.rsprot.protocol.game.outgoing.sound.AmbientSoundStart
import net.rsprot.protocol.game.outgoing.sound.AmbientSoundStop
import net.rsprot.protocol.game.outgoing.sound.MidiJingle
import net.rsprot.protocol.game.outgoing.sound.MidiSongStop
import net.rsprot.protocol.game.outgoing.sound.MidiSongV2
import net.rsprot.protocol.game.outgoing.sound.MidiSongWithSecondary
import net.rsprot.protocol.game.outgoing.sound.SynthSound
import net.rsprot.protocol.game.outgoing.specific.AnimSpecific
import net.rsprot.protocol.game.outgoing.specific.LocAnimSpecific
import net.rsprot.protocol.game.outgoing.specific.MapAnimSpecific
import net.rsprot.protocol.game.outgoing.specific.NpcAnimSpecific
import net.rsprot.protocol.game.outgoing.specific.NpcHeadIconSpecific
import net.rsprot.protocol.game.outgoing.specific.NpcSpotAnimSpecificV2
import net.rsprot.protocol.game.outgoing.specific.ObjCountSpecific
import net.rsprot.protocol.game.outgoing.specific.ObjCustomiseSpecific
import net.rsprot.protocol.game.outgoing.specific.ObjEnabledOpsSpecific
import net.rsprot.protocol.game.outgoing.specific.ObjUncustomiseSpecific
import net.rsprot.protocol.game.outgoing.specific.PlayerSpotAnimSpecificV2
import net.rsprot.protocol.game.outgoing.varp.VarpLong
import net.rsprot.protocol.game.outgoing.varp.VarpReset
import net.rsprot.protocol.game.outgoing.varp.VarpSync

// Server prots identified from the dispatcher cases (243.2 Ghidra 0x54a4f8). "As desktop" ones delegate to RSProt's desktop encoder; the others mirror the client's
// reads (see docs/android-protocol.md for the transform table).

public fun androidCamResetEncoder(): MessageEncoder<CamReset> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CAM_RESET, CamResetEncoder())

public fun androidHintArrowEncoder(): MessageEncoder<HintArrow> =
    AndroidDelegatingEncoder(AndroidGameServerProt.HINT_ARROW, HintArrowEncoder())

public fun androidMessageClanChannelSystemEncoder(huffmanCodecProvider: HuffmanCodecProvider): MessageEncoder<MessageClanChannelSystem> =
    AndroidDelegatingEncoder(AndroidGameServerProt.MESSAGE_CLANCHANNEL_SYSTEM, MessageClanChannelSystemEncoder(huffmanCodecProvider))

public fun androidUpdateIgnoreListEncoder(): MessageEncoder<UpdateIgnoreList> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_IGNORELIST, UpdateIgnoreListEncoder())

public fun androidCamModeEncoder(): MessageEncoder<CamMode> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CAM_MODE, CamModeEncoder())

public fun androidUpdateInvStopTransmitEncoder(): MessageEncoder<UpdateInvStopTransmit> =
    androidEncoder(AndroidGameServerProt.UPDATE_INV_STOPTRANSMIT) { buffer, message -> buffer.p2(message.inventoryId) }

public fun androidUpdateUid192Encoder(): MessageEncoder<UpdateUid192> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_UID192, UpdateUid192Encoder())

public fun androidVarpResetEncoder(): MessageEncoder<VarpReset> =
    AndroidDelegatingEncoder(AndroidGameServerProt.VARP_RESET, VarpResetEncoder())

public fun androidUpdateFriendListEncoder(): MessageEncoder<UpdateFriendList> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_FRIENDLIST, UpdateFriendListEncoder())

public fun androidLogoutWithReasonEncoder(): MessageEncoder<LogoutWithReason> =
    AndroidDelegatingEncoder(AndroidGameServerProt.LOGOUT_WITHREASON, LogoutWithReasonEncoder())

public fun androidUpdateFriendChatChannelSingleUserEncoder(): MessageEncoder<UpdateFriendChatChannelSingleUser> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_FRIENDCHAT_CHANNEL_SINGLEUSER, UpdateFriendChatChannelSingleUserEncoder())

public fun androidLogoutTransferEncoder(): MessageEncoder<LogoutTransfer> =
    AndroidDelegatingEncoder(AndroidGameServerProt.LOGOUT_TRANSFER, LogoutTransferEncoder())

public fun androidMessagePrivateEchoEncoder(huffmanCodecProvider: HuffmanCodecProvider): MessageEncoder<MessagePrivateEcho> =
    AndroidDelegatingEncoder(AndroidGameServerProt.MESSAGE_PRIVATE_ECHO, MessagePrivateEchoEncoder(huffmanCodecProvider))

public fun androidAccountFlagsEncoder(): MessageEncoder<AccountFlags> =
    AndroidDelegatingEncoder(AndroidGameServerProt.ACCOUNT_FLAGS, AccountFlagsEncoder())

public fun androidUpdateTradingPostV2Encoder(): MessageEncoder<UpdateTradingPostV2> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_TRADINGPOST_V2, UpdateTradingPostV2Encoder())

public fun androidUpdateFriendChatChannelFullV2Encoder(): MessageEncoder<UpdateFriendChatChannelFullV2> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_FRIENDCHAT_CHANNEL_FULL_V2, UpdateFriendChatChannelFullV2Encoder())

public fun androidMessageFriendChannelEncoder(huffmanCodecProvider: HuffmanCodecProvider): MessageEncoder<MessageFriendChannel> =
    AndroidDelegatingEncoder(AndroidGameServerProt.MESSAGE_FRIENDCHANNEL, MessageFriendChannelEncoder(huffmanCodecProvider))

public fun androidOculusSyncEncoder(): MessageEncoder<OculusSync> =
    AndroidDelegatingEncoder(AndroidGameServerProt.OCULUS_SYNC, OculusSyncEncoder())

public fun androidResetAnimsEncoder(): MessageEncoder<ResetAnims> =
    AndroidDelegatingEncoder(AndroidGameServerProt.RESET_ANIMS, ResetAnimsEncoder())

public fun androidAnimSpecificEncoder(): MessageEncoder<AnimSpecific> =
    androidEncoder(AndroidGameServerProt.ANIM_SPECIFIC) { buffer, message ->
        buffer.p1(message.delay)
        buffer.p2(message.id)
    }

public fun androidCamShakeEncoder(): MessageEncoder<CamShake> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CAM_SHAKE, CamShakeEncoder())

public fun androidUpdateStockMarketSlotV1Encoder(): MessageEncoder<UpdateStockMarketSlot> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_STOCKMARKET_SLOT, UpdateStockMarketSlotEncoder())

public fun androidCamRotateByEncoder(): MessageEncoder<CamRotateBy> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CAM_ROTATEBY, CamRotateByEncoder())

public fun androidUpdateTradingPostV1Encoder(): MessageEncoder<UpdateTradingPost> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_TRADINGPOST, UpdateTradingPostEncoder())

public fun androidUpdateStockMarketSlotV2Encoder(): MessageEncoder<UpdateStockMarketSlotV2> =
    AndroidDelegatingEncoder(AndroidGameServerProt.UPDATE_STOCKMARKET_SLOT_V2, UpdateStockMarketSlotV2Encoder())

public fun androidVarClanEnableEncoder(): MessageEncoder<VarClanEnable> =
    AndroidDelegatingEncoder(AndroidGameServerProt.VARCLAN_ENABLE, VarClanEnableEncoder())

public fun androidFriendListLoadedEncoder(): MessageEncoder<FriendListLoaded> =
    AndroidDelegatingEncoder(AndroidGameServerProt.FRIENDLIST_LOADED, FriendListLoadedEncoder())

public fun androidSynthSoundEncoder(): MessageEncoder<SynthSound> =
    AndroidDelegatingEncoder(AndroidGameServerProt.SYNTH_SOUND, SynthSoundEncoder())

public fun androidCamRotateToEncoder(): MessageEncoder<CamRotateTo> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CAM_ROTATETO, CamRotateToEncoder())

public fun androidSetInteractionModeEncoder(): MessageEncoder<SetInteractionMode> =
    AndroidDelegatingEncoder(AndroidGameServerProt.SET_INTERACTION_MODE, SetInteractionModeEncoder())

public fun androidCamTargetV3Encoder(): MessageEncoder<CamTargetV2> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CAM_TARGET_V2, CamTargetV2Encoder())

public fun androidSendPingEncoder(): MessageEncoder<SendPing> =
    AndroidDelegatingEncoder(AndroidGameServerProt.SEND_PING, SendPingEncoder())

public fun androidMessagePrivateEncoder(huffmanCodecProvider: HuffmanCodecProvider): MessageEncoder<MessagePrivate> =
    AndroidDelegatingEncoder(AndroidGameServerProt.MESSAGE_PRIVATE, MessagePrivateEncoder(huffmanCodecProvider))

public fun androidCamSmoothResetEncoder(): MessageEncoder<CamSmoothReset> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CAM_SMOOTHRESET, CamSmoothResetEncoder())

public fun androidVarpSyncEncoder(): MessageEncoder<VarpSync> =
    AndroidDelegatingEncoder(AndroidGameServerProt.VARP_SYNC, VarpSyncEncoder())

public fun androidTriggerOnDialogAbortEncoder(): MessageEncoder<TriggerOnDialogAbort> =
    AndroidDelegatingEncoder(AndroidGameServerProt.TRIGGER_ONDIALOGABORT, TriggerOnDialogAbortEncoder())

public fun androidResetInteractionModeEncoder(): MessageEncoder<ResetInteractionMode> =
    AndroidDelegatingEncoder(AndroidGameServerProt.RESET_INTERACTION_MODE, ResetInteractionModeEncoder())

public fun androidMessageClanChannelEncoder(huffmanCodecProvider: HuffmanCodecProvider): MessageEncoder<MessageClanChannel> =
    AndroidDelegatingEncoder(AndroidGameServerProt.MESSAGE_CLANCHANNEL, MessageClanChannelEncoder(huffmanCodecProvider))

public fun androidVarClanEncoder(): MessageEncoder<VarClan> =
    AndroidDelegatingEncoder(AndroidGameServerProt.VARCLAN, VarClanEncoder())

public fun androidVarClanDisableEncoder(): MessageEncoder<VarClanDisable> =
    AndroidDelegatingEncoder(AndroidGameServerProt.VARCLAN_DISABLE, VarClanDisableEncoder())

public fun androidCamUnlockEncoder(): MessageEncoder<CamUnlock> =
    androidEncoder(AndroidGameServerProt.CAM_UNLOCK) { buffer, message -> buffer.p1(if (message.unlock) 1 else 0) }

public fun androidGroupVarIntEncoder(): MessageEncoder<GroupVarInt> =
    AndroidDelegatingEncoder(AndroidGameServerProt.GROUP_VAR_INT, GroupVarIntEncoder())

public fun androidObjUnlockResetEncoder(): MessageEncoder<ObjUnlockReset> =
    AndroidDelegatingEncoder(AndroidGameServerProt.OBJUNLOCK_RESET, ObjUnlockResetEncoder())

public fun androidUrlOpenEncoder(): MessageEncoder<UrlOpen> =
    AndroidDelegatingEncoder(AndroidGameServerProt.URL_OPEN, UrlOpenEncoder())

public fun androidClanChannelFullEncoder(): MessageEncoder<ClanChannelFull> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CLANCHANNEL_FULL, ClanChannelFullEncoder())

public fun androidClanSettingsFullEncoder(): MessageEncoder<ClanSettingsFull> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CLANSETTINGS_FULL, ClanSettingsFullEncoder())

public fun androidClanSettingsDeltaEncoder(): MessageEncoder<ClanSettingsDelta> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CLANSETTINGS_DELTA, ClanSettingsDeltaEncoder())

public fun androidClanChannelDeltaEncoder(): MessageEncoder<ClanChannelDelta> =
    AndroidDelegatingEncoder(AndroidGameServerProt.CLANCHANNEL_DELTA, ClanChannelDeltaEncoder())

public fun androidGroupVarEncoder(): MessageEncoder<GroupVar> =
    AndroidDelegatingEncoder(AndroidGameServerProt.GROUP_VAR, GroupVarEncoder())

public fun androidObjUnlockUpdateEncoder(): MessageEncoder<ObjUnlockUpdate> =
    AndroidDelegatingEncoder(AndroidGameServerProt.OBJUNLOCK_UPDATE, ObjUnlockUpdateEncoder())

public fun androidGroupFullEncoder(): MessageEncoder<GroupFull> =
    AndroidDelegatingEncoder(AndroidGameServerProt.GROUP_FULL, GroupFullEncoder())

public fun androidGroupVarLongEncoder(): MessageEncoder<GroupVarLong> =
    AndroidDelegatingEncoder(AndroidGameServerProt.GROUP_VAR_LONG, GroupVarLongEncoder())

public class AndroidNpcHeadIconSpecificEncoder : MessageEncoder<NpcHeadIconSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.NPC_HEADICON_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: NpcHeadIconSpecific) {
        buffer.p1Alt1(message.headIconSlot)
        buffer.p2(message.spriteIndex)
        buffer.p4Alt3(message.spriteGroup)
        buffer.p2(message.index)
    }
}

public class AndroidObjCustomiseSpecificV1Encoder : MessageEncoder<ObjCustomiseSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.OBJ_CUSTOMISE_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ObjCustomiseSpecific) {
        buffer.p2Alt3(message.model)
        buffer.p4Alt1(message.coordGrid.packed)
        buffer.p2(message.recol)
        buffer.p2(message.recolIndex)
        buffer.p2Alt3(message.retex)
        buffer.p2Alt2(message.retexIndex)
        buffer.p4Alt1(message.quantity)
        buffer.p2Alt2(message.id)
    }
}

public class AndroidChatFilterSettingsPrivateChatEncoder : MessageEncoder<ChatFilterSettingsPrivateChat> {
    override val prot: ServerProt = AndroidGameServerProt.CHAT_FILTER_SETTINGS_PRIVATECHAT

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ChatFilterSettingsPrivateChat) {
        buffer.p1(message.privateChatFilter)
    }
}

public class AndroidIfSetColourEncoder : MessageEncoder<IfSetColour> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETCOLOUR

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetColour) {
        buffer.p2Alt2(message.colour15BitPacked)
        buffer.pCombinedId(message.combinedId)
    }
}

public class AndroidMinimapToggleEncoder : MessageEncoder<MinimapToggle> {
    override val prot: ServerProt = AndroidGameServerProt.MINIMAP_TOGGLE

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MinimapToggle) {
        buffer.p1(message.minimapState)
    }
}

public class AndroidNpcSpotAnimSpecificEncoder : MessageEncoder<NpcSpotAnimSpecificV2> {
    override val prot: ServerProt = AndroidGameServerProt.NPC_SPOTANIM_SPECIFIC_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: NpcSpotAnimSpecificV2) {
        buffer.p2Alt2(message.id)
        buffer.p2Alt3(message.index)
        buffer.p1Alt3(message.slot)
        buffer.p4Alt1((message.height shl 16) or message.delay)
    }
}

public class AndroidIfSetPositionEncoder : MessageEncoder<IfSetPosition> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETPOSITION

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetPosition) {
        buffer.pCombinedId(message.combinedId)
        buffer.p2Alt3(message.x)
        buffer.p2Alt2(message.y)
    }
}

public class AndroidIfClearInvEncoder : MessageEncoder<IfClearInv> {
    override val prot: ServerProt = AndroidGameServerProt.IF_CLEARINV

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfClearInv) {
        buffer.pCombinedIdAlt3(message.combinedId)
    }
}

public class AndroidVarpLongEncoder : MessageEncoder<VarpLong> {
    override val prot: ServerProt = AndroidGameServerProt.VARP_LONG

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: VarpLong) {
        buffer.p4Alt3((message.value ushr 32).toInt())
        buffer.p4Alt3(message.value.toInt())
        buffer.p2(message.id)
    }
}

public class AndroidMidiSongV2Encoder : MessageEncoder<MidiSongV2> {
    override val prot: ServerProt = AndroidGameServerProt.MIDI_SONG_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MidiSongV2) {
        buffer.p2Alt1(message.fadeOutDelay)
        buffer.p2Alt3(message.id)
        buffer.p2Alt1(message.fadeInSpeed)
        buffer.p2Alt3(message.fadeInDelay)
        buffer.p2Alt1(message.fadeOutSpeed)
    }
}

public class AndroidUpdateRebootTimerV2Encoder : MessageEncoder<UpdateRebootTimerV2> {
    override val prot: ServerProt = AndroidGameServerProt.UPDATE_REBOOT_TIMER_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: UpdateRebootTimerV2) {
        when (val mes = message.messageType) {
            UpdateRebootTimerV2.ClearUpdateMessage -> buffer.pjstr("\u0018")
            UpdateRebootTimerV2.IgnoreUpdateMessage -> buffer.pjstr("")
            is UpdateRebootTimerV2.SetUpdateMessage -> buffer.pjstr(mes.message)
        }
        buffer.p2Alt2(message.gameCycles)
    }
}

public class AndroidIfSetPlayerModelBaseColourEncoder : MessageEncoder<IfSetPlayerModelBaseColour> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETPLAYERMODEL_BASECOLOUR

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetPlayerModelBaseColour) {
        buffer.p1Alt3(message.index)
        buffer.pCombinedIdAlt1(message.combinedId)
        buffer.p1Alt1(message.colour)
    }
}

public class AndroidMidiSongWithSecondaryEncoder : MessageEncoder<MidiSongWithSecondary> {
    override val prot: ServerProt = AndroidGameServerProt.MIDI_SONG_WITHSECONDARY

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MidiSongWithSecondary) {
        buffer.p2(message.fadeInDelay)
        buffer.p2Alt2(message.primaryId)
        buffer.p2Alt3(message.fadeInSpeed)
        buffer.p2Alt2(message.fadeOutDelay)
        buffer.p2Alt2(message.fadeOutSpeed)
        buffer.p2Alt3(message.secondaryId)
    }
}

public class AndroidChatFilterSettingsEncoder : MessageEncoder<ChatFilterSettings> {
    override val prot: ServerProt = AndroidGameServerProt.CHAT_FILTER_SETTINGS

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ChatFilterSettings) {
        buffer.p1Alt3(message.tradeChatFilter)
        buffer.p1Alt2(message.publicChatFilter)
    }
}

public class AndroidMidiJingleEncoder : MessageEncoder<MidiJingle> {
    override val prot: ServerProt = AndroidGameServerProt.MIDI_JINGLE

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MidiJingle) {
        buffer.p2(message.id)
        buffer.p3Alt1(message.lengthInMillis)
    }
}

public class AndroidIfSetPlayerModelObjEncoder : MessageEncoder<IfSetPlayerModelObj> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETPLAYERMODEL_OBJ

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetPlayerModelObj) {
        buffer.p4(message.obj)
        buffer.pCombinedIdAlt1(message.combinedId)
    }
}

public class AndroidMidiSongStopEncoder : MessageEncoder<MidiSongStop> {
    override val prot: ServerProt = AndroidGameServerProt.MIDI_SONG_STOP

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MidiSongStop) {
        buffer.p2Alt3(message.fadeOutDelay)
        buffer.p2(message.fadeOutSpeed)
    }
}

public class AndroidNpcAnimSpecificEncoder : MessageEncoder<NpcAnimSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.NPC_ANIM_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: NpcAnimSpecific) {
        buffer.p1Alt1(message.delay)
        buffer.p2Alt3(message.index)
        buffer.p2Alt2(message.id)
    }
}

public class AndroidObjEnabledOpsSpecificEncoder : MessageEncoder<ObjEnabledOpsSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.OBJ_ENABLED_OPS_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ObjEnabledOpsSpecific) {
        buffer.p1(message.opFlags.toInt())
        buffer.p2Alt2(message.id)
        buffer.p4Alt2(message.coordGrid.packed)
    }
}

public class AndroidObjUncustomiseSpecificEncoder : MessageEncoder<ObjUncustomiseSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.OBJ_UNCUSTOMISE_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ObjUncustomiseSpecific) {
        buffer.p4Alt2(message.coordGrid.packed)
        buffer.p2Alt3(message.id)
        buffer.p4Alt1(message.quantity)
    }
}

public class AndroidPlayerSpotAnimSpecificEncoder : MessageEncoder<PlayerSpotAnimSpecificV2> {
    override val prot: ServerProt = AndroidGameServerProt.PLAYER_SPOTANIM_SPECIFIC_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: PlayerSpotAnimSpecificV2) {
        buffer.p2Alt3(message.index)
        buffer.p1Alt2(message.slot)
        buffer.p2Alt1(message.height)
        buffer.p2Alt1(message.delay)
        buffer.p2Alt1(message.id)
    }
}

public class AndroidIfSetPlayerModelSelfEncoder : MessageEncoder<IfSetPlayerModelSelf> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETPLAYERMODEL_SELF

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetPlayerModelSelf) {
        buffer.pCombinedId(message.combinedId)
        buffer.p1(if (message.copyObjs) 1 else 0)
    }
}

public class AndroidIfSetPlayerModelBodyTypeEncoder : MessageEncoder<IfSetPlayerModelBodyType> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETPLAYERMODEL_BODYTYPE

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetPlayerModelBodyType) {
        buffer.pCombinedId(message.combinedId)
        buffer.p1Alt3(message.bodyType)
    }
}

public class AndroidLocAnimSpecificEncoder : MessageEncoder<LocAnimSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.LOC_ANIM_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: LocAnimSpecific) {
        buffer.p3Alt2(message.coordInBuildAreaPacked)
        buffer.p1Alt1(message.locPropertiesPacked)
        buffer.p2(message.id)
    }
}

public class AndroidIfSetAngleEncoder : MessageEncoder<IfSetAngle> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETANGLE

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetAngle) {
        buffer.p2Alt2(message.angleX)
        buffer.p2Alt3(message.angleY)
        buffer.pCombinedIdAlt1(message.combinedId)
        buffer.p2Alt3(message.zoom)
    }
}

public class AndroidCamTargetV4Encoder : MessageEncoder<CamTargetV3> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_TARGET_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamTargetV3) {
        when (val type = message.type) {
            is CamTargetV3.PlayerCamTarget -> { buffer.p1Alt1(0); buffer.p4Alt3(type.index) }
            is CamTargetV3.NpcCamTarget -> { buffer.p1Alt1(1); buffer.p4Alt3(type.index) }
            is CamTargetV3.WorldEntityTarget -> { buffer.p1Alt1(2); buffer.p4Alt3(type.index) }
            is CamTargetV3.CoordGridTarget -> { buffer.p1Alt1(3); buffer.p4Alt3(type.coordGrid.packed) }
        }
    }
}

public class AndroidMapAnimSpecificEncoder : MessageEncoder<MapAnimSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.MAP_ANIM_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MapAnimSpecific) {
        buffer.p2Alt2(message.id)
        buffer.p2Alt2(message.delay)
        buffer.p1Alt1(message.height)
        buffer.p3Alt3(message.coordInBuildAreaPacked)
    }
}

public class AndroidSetPlayerOpEncoder : MessageEncoder<SetPlayerOp> {
    override val prot: ServerProt = AndroidGameServerProt.SET_PLAYER_OP

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: SetPlayerOp) {
        buffer.p1Alt1(if (message.priority) 1 else 0)
        buffer.pjstr(message.op ?: "null")
        buffer.p1(message.id)
    }
}

public class AndroidObjCountSpecificEncoder : MessageEncoder<ObjCountSpecific> {
    override val prot: ServerProt = AndroidGameServerProt.OBJ_COUNT_SPECIFIC

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: ObjCountSpecific) {
        buffer.p4Alt2(message.coordGrid.packed)
        buffer.p2Alt1(message.id)
        buffer.p4Alt1(message.oldQuantity)
        buffer.p4Alt3(message.newQuantity)
    }
}

public class AndroidIfSetRotateSpeedEncoder : MessageEncoder<IfSetRotateSpeed> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETROTATESPEED

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetRotateSpeed) {
        buffer.pCombinedIdAlt2(message.combinedId)
        buffer.p2Alt1(message.ySpeed)
        buffer.p2(message.xSpeed)
    }
}

public class AndroidIfSetScrollPosEncoder : MessageEncoder<IfSetScrollPos> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETSCROLLPOS

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetScrollPos) {
        buffer.p2Alt2(message.scrollPos)
        buffer.pCombinedIdAlt1(message.combinedId)
    }
}

public class AndroidIfMoveSubEncoder : MessageEncoder<IfMoveSub> {
    override val prot: ServerProt = AndroidGameServerProt.IF_MOVESUB

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfMoveSub) {
        buffer.pCombinedIdAlt1(message.sourceCombinedId)
        buffer.pCombinedId(message.destinationCombinedId)
    }
}

public class AndroidIfSetObjectEncoder : MessageEncoder<IfSetObject> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETOBJECT

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetObject) {
        buffer.p2Alt3(message.obj)
        buffer.p4Alt2(message.count)
        buffer.pCombinedIdAlt2(message.combinedId)
    }
}

public class AndroidCamMoveToArcV3Encoder : MessageEncoder<CamMoveToArcV3> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_MOVETO_ARC_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamMoveToArcV3) {
        buffer.p1Alt2(if (message.ignoreTerrain) 1 else 0)
        buffer.p2(message.cycles)
        buffer.p2Alt2(message.destinationX)
        buffer.p2Alt2(message.destinationZ)
        buffer.p1Alt1(message.easing.id)
        buffer.p2Alt1(message.height)
        buffer.p2Alt1(message.centerX)
        buffer.p1Alt1(if (message.heightRelative) 1 else 0)
        buffer.p2Alt3(message.centerZ)
    }
}

public class AndroidIfSetModelV2Encoder : MessageEncoder<IfSetModelV2> {
    override val prot: ServerProt = AndroidGameServerProt.IF_SETMODEL_V2

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: IfSetModelV2) {
        buffer.p4(message.model)
        buffer.pCombinedId(message.combinedId)
    }
}

public class AndroidCamLookAtV3Encoder : MessageEncoder<CamLookAtV3> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_LOOKAT_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamLookAtV3) {
        buffer.p2Alt3(message.x)
        buffer.p2Alt1(message.height)
        buffer.p1(message.rate2)
        buffer.p1Alt2(message.rate)
        buffer.p1Alt1(if (message.heightRelative) 1 else 0)
        buffer.p2Alt3(message.z)
    }
}

public class AndroidCamMoveToCyclesV3Encoder : MessageEncoder<CamMoveToCyclesV3> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_MOVETO_CYCLES_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamMoveToCyclesV3) {
        buffer.p2Alt3(message.cycles)
        buffer.p1Alt1(if (message.ignoreTerrain) 1 else 0)
        buffer.p2(message.z)
        buffer.p2Alt2(message.x)
        buffer.p1Alt1(message.easing.id)
        buffer.p1Alt1(if (message.heightRelative) 1 else 0)
        buffer.p2Alt1(message.height)
    }
}

public class AndroidCamMoveToV3Encoder : MessageEncoder<CamMoveToV3> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_MOVETO_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamMoveToV3) {
        buffer.p2Alt1(message.z)
        buffer.p2(message.x)
        buffer.p1(if (message.heightRelative) 1 else 0)
        buffer.p1Alt1(message.rate)
        buffer.p2Alt2(message.height)
        buffer.p1Alt1(message.rate2)
    }
}

public class AndroidCamRotateToCoordinateV3Encoder : MessageEncoder<CamRotateToCoordinateV3> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_ROTATETO_COORDINATE_V3

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamRotateToCoordinateV3) {
        buffer.p2Alt1(message.height)
        buffer.p1Alt1(if (message.trackTarget) 1 else 0)
        buffer.p1(if (message.heightRelative) 1 else 0)
        buffer.p1(message.easing.id)
        buffer.p2Alt2(message.cycles)
        buffer.p2Alt3(message.z)
        buffer.p2(message.x)
    }
}

public class AndroidCamLookAtCyclesEncoder : MessageEncoder<CamLookAtCycles> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_LOOKAT_CYCLES

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamLookAtCycles) {
        buffer.p2Alt2(message.height)
        buffer.p1(if (message.heightRelative) 1 else 0)
        buffer.p2Alt3(message.z)
        buffer.p1Alt2(message.easing.id)
        buffer.p2Alt3(message.x)
        buffer.p2Alt2(message.cycles)
    }
}

public class AndroidAmbientSoundStartEncoder : MessageEncoder<AmbientSoundStart> {
    override val prot: ServerProt = AndroidGameServerProt.AMBIENTSOUND_START

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: AmbientSoundStart) {
        buffer.p1(if (message.fade) 1 else 0)
        buffer.p2Alt3(message.id)
    }
}

public class AndroidMidiSwapEncoder : MessageEncoder<MidiSwap> {
    override val prot: ServerProt = AndroidGameServerProt.MIDI_SWAP

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: MidiSwap) {
        buffer.p2Alt3(message.fadeOutSpeed)
        buffer.p2Alt1(message.fadeInDelay)
        buffer.p2(message.fadeOutDelay)
        buffer.p2Alt1(message.fadeInSpeed)
    }
}

public class AndroidCamSkyboxEncoder : MessageEncoder<CamSkybox> {
    override val prot: ServerProt = AndroidGameServerProt.CAM_SKYBOX

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: CamSkybox) {
        buffer.p4Alt1(message.model)
    }
}

public class AndroidAmbientSoundStopEncoder : MessageEncoder<AmbientSoundStop> {
    override val prot: ServerProt = AndroidGameServerProt.AMBIENTSOUND_STOP

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: AmbientSoundStop) {
        buffer.p1Alt1(if (message.fade) 1 else 0)
    }
}

/** Cases 113 (npc) / 20 (loc) / 115 (obj, by elimination): one byte, b & 1 stored in a settings struct. */
public class AndroidHideNpcOpsEncoder : MessageEncoder<HideNpcOps> {
    override val prot: ServerProt = AndroidGameServerProt.HIDENPCOPS

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: HideNpcOps) {
        buffer.pboolean(message.hidden)
    }
}

public class AndroidHideLocOpsEncoder : MessageEncoder<HideLocOps> {
    override val prot: ServerProt = AndroidGameServerProt.HIDELOCOPS

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: HideLocOps) {
        buffer.pboolean(message.hidden)
    }
}

public class AndroidHideObjOpsEncoder : MessageEncoder<HideObjOps> {
    override val prot: ServerProt = AndroidGameServerProt.HIDEOBJOPS

    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: HideObjOps) {
        buffer.pboolean(message.hidden)
    }
}

public fun androidSiteSettingsEncoder(): MessageEncoder<net.rsprot.protocol.game.outgoing.misc.client.SiteSettings> =
    AndroidDelegatingEncoder(AndroidGameServerProt.SITE_SETTINGS, net.rsprot.protocol.game.outgoing.codec.misc.client.SiteSettingsEncoder())

public fun androidIfResyncV2Encoder(): MessageEncoder<net.rsprot.protocol.game.outgoing.interfaces.IfResyncV2> =
    AndroidDelegatingEncoder(AndroidGameServerProt.IF_RESYNC_V2, net.rsprot.protocol.game.outgoing.codec.interfaces.IfResyncV2Encoder())

public fun androidSetMapFlagV2Encoder(): MessageEncoder<net.rsprot.protocol.game.outgoing.misc.player.SetMapFlagV2> =
    AndroidDelegatingEncoder(AndroidGameServerProt.SET_MAP_FLAG_V2, net.rsprot.protocol.game.outgoing.codec.misc.player.SetMapFlagV2Encoder())

public class AndroidObjCustomiseSpecificV2Encoder :
    MessageEncoder<net.rsprot.protocol.game.outgoing.specific.ObjCustomiseSpecificV2> {
    override val prot: ServerProt = AndroidGameServerProt.OBJ_CUSTOMISE_SPECIFIC_V2

    override fun encode(
        streamCipher: StreamCipher,
        buffer: JagByteBuf,
        message: net.rsprot.protocol.game.outgoing.specific.ObjCustomiseSpecificV2,
    ) {
        buffer.p2Alt2(message.model)
        buffer.p4(message.quantity)
        buffer.p1Alt1(message.recolours.size)
        for ((index, value) in message.recolours) {
            buffer.p1Alt1(index)
            buffer.p2(value)
        }
        val colour = message.colour
        buffer.p1Alt2(if (colour != null) 0xFF else 0)
        if (colour != null) buffer.p2(colour)
        buffer.p2Alt2(message.id)
        buffer.p1(message.retextures.size)
        for ((index, value) in message.retextures) {
            buffer.p1Alt3(index)
            buffer.p2Alt2(value)
        }
        buffer.p4(message.coordGrid.packed)
    }
}

public class AndroidProjAnimSpecificV4Encoder :
    MessageEncoder<net.rsprot.protocol.game.outgoing.specific.ProjAnimSpecificV5> {
    override val prot: ServerProt = AndroidGameServerProt.PROJANIM_SPECIFIC_V5

    override fun encode(
        streamCipher: StreamCipher,
        buffer: JagByteBuf,
        message: net.rsprot.protocol.game.outgoing.specific.ProjAnimSpecificV5,
    ) {
        buffer.p4(message.start.packed)
        buffer.p2Alt1(message.startTime)
        buffer.p1(message.angle)
        buffer.p2Alt2(message.id)
        buffer.p3Alt1(message.targetIndex)
        buffer.p3Alt1(message.sourceIndex)
        buffer.p4Alt1(message.end.packed)
        buffer.p2Alt2(message.endTime)
        buffer.p2(message.endHeight)
        buffer.p2Alt2(message.startHeight)
        buffer.p2Alt2(message.progress)
    }
}

public class AndroidRebuildRegionV2Encoder :
    MessageEncoder<net.rsprot.protocol.game.outgoing.map.RebuildRegionV2> {
    override val prot: ServerProt = AndroidGameServerProt.REBUILD_REGION_V2

    override fun encode(
        streamCipher: StreamCipher,
        buffer: JagByteBuf,
        message: net.rsprot.protocol.game.outgoing.map.RebuildRegionV2,
    ) {
        buffer.p2Alt1(message.zoneX)
        buffer.p1Alt1(if (message.reload) 1 else 0)
        buffer.p2Alt2(message.zoneZ)
        val zones = message.zones
        val mapsquares = HashSet<Int>()
        for (zone in zones) if (zone != null) mapsquares += zone.mapsquareId
        buffer.p2(mapsquares.size)
        buffer.buffer.ensureWritable(((27 * zones.size) + 32) ushr 3)
        val bitbuf = buffer.buffer.toBitBuf()
        bitbuf.use {
            for (zone in zones) {
                if (zone == null) {
                    bitbuf.pBits(1, 0)
                    continue
                }
                bitbuf.pBits(1, 1)
                bitbuf.pBits(26, zone.referenceZone.packed)
            }
        }
    }
}

private class AndroidLambdaEncoder<T : net.rsprot.protocol.message.OutgoingMessage>(
    override val prot: ServerProt,
    private val write: (JagByteBuf, T) -> Unit,
) : MessageEncoder<T> {
    override fun encode(streamCipher: StreamCipher, buffer: JagByteBuf, message: T) = write(buffer, message)
}

private fun <T : net.rsprot.protocol.message.OutgoingMessage> androidEncoder(
    prot: ServerProt,
    write: (JagByteBuf, T) -> Unit,
): MessageEncoder<T> = AndroidLambdaEncoder(prot, write)
