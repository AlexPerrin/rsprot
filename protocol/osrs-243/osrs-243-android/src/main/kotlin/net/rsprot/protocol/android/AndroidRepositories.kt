package net.rsprot.protocol.android

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.provider.HuffmanCodecProvider
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.ClientProtCategory
import net.rsprot.protocol.ProtRepository
import net.rsprot.protocol.common.client.OldSchoolClientType
import net.rsprot.protocol.game.incoming.GameClientProtCategory
import net.rsprot.protocol.game.outgoing.map.RebuildLoginV2
import net.rsprot.protocol.game.outgoing.map.RebuildNormalV3
import net.rsprot.protocol.game.outgoing.misc.client.ReflectionChecker
import net.rsprot.protocol.game.outgoing.misc.client.SetHeatmapEnabled
import net.rsprot.protocol.game.outgoing.prot.DesktopGameMessageEncoderRepository
import net.rsprot.protocol.game.outgoing.zone.header.UpdateZonePartialEnclosedV2
import net.rsprot.protocol.internal.login.LoginCrcDecoder
import net.rsprot.protocol.loginprot.incoming.codec.DesktopLoginCrcDecoder
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprot.protocol.message.IncomingMessage
import net.rsprot.protocol.message.OutgoingMessage
import net.rsprot.protocol.message.codec.MessageDecoder
import net.rsprot.protocol.message.codec.incoming.MessageDecoderRepository
import net.rsprot.protocol.message.codec.incoming.MessageDecoderRepositoryBuilder
import net.rsprot.protocol.message.codec.outgoing.MessageEncoderRepository
import net.rsprot.protocol.message.codec.outgoing.MessageEncoderRepositoryBuilder

public object AndroidGameMessageEncoderRepository {
    @ExperimentalStdlibApi
    public fun build(huffmanCodecProvider: HuffmanCodecProvider): MessageEncoderRepository<AndroidGameServerProt> =
        MessageEncoderRepositoryBuilder(ProtRepository.of<AndroidGameServerProt>()).apply {
            bind(AndroidUpdateStatV2Encoder())
            bindWithAlts(AndroidRebuildNormalV2Encoder(), RebuildLoginV2::class.java, RebuildNormalV3::class.java)
            bind(AndroidUpdateRunWeightEncoder())
            bind(AndroidUpdateInvFullEncoder())
            bind(androidUpdateInvPartialEncoder())
            bind(AndroidSetNpcUpdateOriginEncoder())
            bind(AndroidVarpSmallEncoder())
            bind(AndroidVarpLargeEncoder())
            bind(AndroidIfSetEventsV2Encoder())
            bind(AndroidLogoutEncoder())
            bind(AndroidServerTickEndEncoder())
            bind(AndroidIfOpenSubEncoder())
            bind(AndroidIfOpenTopEncoder())
            bind(androidMessageGameEncoder())
            bind(androidRunClientScriptEncoder())
            bind(AndroidPlayerInfoEncoder())
            bind(AndroidSetActiveWorldV2Encoder())
            bind(AndroidUpdateRunEnergyEncoder())
            bind(androidNpcInfoSmallV6Encoder())
            bind(AndroidObjAddSpecificEncoder())
            bind(AndroidIfSetAnimEncoder())
            bind(AndroidIfSetNpcHeadActiveEncoder())
            bind(AndroidIfSetNpcHeadEncoder())
            bind(AndroidIfCloseSubEncoder())
            bind(AndroidIfSetTextEncoder())
            bind(AndroidObjDelSpecificEncoder())
            bind(androidNpcInfoLargeV6Encoder())
            bind(AndroidUpdateZonePartialFollowsEncoder())
            bind(AndroidUpdateZoneFullFollowsEncoder())
            bind(AndroidUpdateZonePartialEnclosedEncoder())
            bind(AndroidLocAddChangeV2Encoder())
            bind(AndroidLocAddChangeV3Encoder())
            bind(AndroidLocDelEncoder())
            bind(AndroidMapAnimEncoder())
            bind(AndroidLocAnimEncoder())
            bind(AndroidSoundAreaEncoder())
            bind(androidCamResetEncoder())
            bind(androidHintArrowEncoder())
            bind(androidMessageClanChannelSystemEncoder(huffmanCodecProvider))
            bind(androidUpdateIgnoreListEncoder())
            bind(androidCamModeEncoder())
            bind(androidUpdateInvStopTransmitEncoder())
            bind(androidUpdateUid192Encoder())
            bind(androidVarpResetEncoder())
            bind(androidUpdateFriendListEncoder())
            bind(androidLogoutWithReasonEncoder())
            bind(androidUpdateFriendChatChannelSingleUserEncoder())
            bind(androidLogoutTransferEncoder())
            bind(androidMessagePrivateEchoEncoder(huffmanCodecProvider))
            bind(androidAccountFlagsEncoder())
            bind(androidUpdateTradingPostV2Encoder())
            bind(androidUpdateFriendChatChannelFullV2Encoder())
            bind(androidMessageFriendChannelEncoder(huffmanCodecProvider))
            bind(androidOculusSyncEncoder())
            bind(androidResetAnimsEncoder())
            bind(androidAnimSpecificEncoder())
            bind(androidCamShakeEncoder())
            bind(androidUpdateStockMarketSlotV1Encoder())
            bind(androidCamRotateByEncoder())
            bind(androidUpdateTradingPostV1Encoder())
            bind(androidUpdateStockMarketSlotV2Encoder())
            bind(androidVarClanEnableEncoder())
            bind(androidFriendListLoadedEncoder())
            bind(androidSynthSoundEncoder())
            bind(androidCamRotateToEncoder())
            bind(androidSetInteractionModeEncoder())
            bind(androidCamTargetV3Encoder())
            bind(androidSendPingEncoder())
            bind(androidMessagePrivateEncoder(huffmanCodecProvider))
            bind(androidCamSmoothResetEncoder())
            bind(androidVarpSyncEncoder())
            bind(androidTriggerOnDialogAbortEncoder())
            bind(androidResetInteractionModeEncoder())
            bind(androidMessageClanChannelEncoder(huffmanCodecProvider))
            bind(androidVarClanEncoder())
            bind(androidUrlOpenEncoder())
            bind(androidClanChannelFullEncoder())
            bind(androidClanSettingsFullEncoder())
            bind(androidClanSettingsDeltaEncoder())
            bind(androidClanChannelDeltaEncoder())
            bind(androidVarClanDisableEncoder())
            bind(androidCamUnlockEncoder())
            bind(androidGroupVarIntEncoder())
            bind(androidObjUnlockResetEncoder())
            bind(androidGroupVarEncoder())
            bind(androidObjUnlockUpdateEncoder())
            bind(androidGroupFullEncoder())
            bind(androidGroupVarLongEncoder())
            bind(AndroidNpcHeadIconSpecificEncoder())
            bind(AndroidObjCustomiseSpecificV1Encoder())
            bind(AndroidChatFilterSettingsPrivateChatEncoder())
            bind(AndroidIfSetColourEncoder())
            bind(AndroidMinimapToggleEncoder())
            bind(AndroidHideNpcOpsEncoder())
            bind(AndroidHideLocOpsEncoder())
            bind(AndroidHideObjOpsEncoder())
            bind(androidSiteSettingsEncoder())
            bind(androidIfResyncV2Encoder())
            bind(androidSetMapFlagV2Encoder())
            bind(AndroidObjCustomiseSpecificV2Encoder())
            bind(AndroidProjAnimSpecificV4Encoder())
            bind(AndroidRebuildRegionV2Encoder())
            bind(AndroidNpcSpotAnimSpecificEncoder())
            bind(AndroidIfSetPositionEncoder())
            bind(AndroidIfClearInvEncoder())
            bind(AndroidVarpLongEncoder())
            bind(AndroidMidiSongV2Encoder())
            bind(AndroidUpdateRebootTimerV2Encoder())
            bind(AndroidIfSetPlayerModelBaseColourEncoder())
            bind(AndroidMidiSongWithSecondaryEncoder())
            bind(AndroidChatFilterSettingsEncoder())
            bind(AndroidMidiJingleEncoder())
            bind(AndroidIfSetPlayerModelObjEncoder())
            bind(AndroidMidiSongStopEncoder())
            bind(AndroidNpcAnimSpecificEncoder())
            bind(AndroidObjEnabledOpsSpecificEncoder())
            bind(AndroidObjUncustomiseSpecificEncoder())
            bind(AndroidPlayerSpotAnimSpecificEncoder())
            bind(AndroidIfSetPlayerModelSelfEncoder())
            bind(AndroidIfSetPlayerModelBodyTypeEncoder())
            bind(AndroidLocAnimSpecificEncoder())
            bind(AndroidIfSetAngleEncoder())
            bind(AndroidCamTargetV4Encoder())
            bind(AndroidMapAnimSpecificEncoder())
            bind(AndroidSetPlayerOpEncoder())
            bind(AndroidObjCountSpecificEncoder())
            bind(AndroidIfSetRotateSpeedEncoder())
            bind(AndroidIfSetScrollPosEncoder())
            bind(AndroidIfMoveSubEncoder())
            bind(AndroidIfSetObjectEncoder())
            bind(AndroidCamMoveToArcV3Encoder())
            bind(AndroidIfSetModelV2Encoder())
            bind(AndroidCamLookAtV3Encoder())
            bind(AndroidCamMoveToCyclesV3Encoder())
            bind(AndroidCamMoveToV3Encoder())
            bind(AndroidCamRotateToCoordinateV3Encoder())
            bind(AndroidCamLookAtCyclesEncoder())
            bind(AndroidAmbientSoundStartEncoder())
            bind(AndroidCamSkyboxEncoder())
            bind(AndroidMidiSwapEncoder())
            bind(AndroidAmbientSoundStopEncoder())
            bind(AndroidIfSetHideEncoder())
            bind(AndroidIfSetPlayerHeadEncoder())
            bind(androidPacketGroupStartEncoder())
            bind(androidWorldEntityInfoV7Encoder())
            bind(androidRebuildWorldEntityV2Encoder())
            bind(androidHiscoreReplyEncoder())
            bind(androidSetWebsiteTokenEncoder())
        }.build().also { requireBound(it, DesktopGameMessageEncoderRepository.build(huffmanCodecProvider)) }

    /**
     * The desktop client's messages an Android client is never sent: the first two have no packet in the 243.3 client;
     * the last holds a payload in the desktop layout, and [AndroidUpdateZonePartialEnclosed] is its Android form.
     */
    private val DESKTOP_ONLY: Set<Class<out OutgoingMessage>> =
        setOf(ReflectionChecker::class.java, SetHeatmapEnabled::class.java, UpdateZonePartialEnclosedV2::class.java)

    /** A message with no encoder closes the connection of the player it is sent to, so a server with one does not start. */
    private fun requireBound(
        android: MessageEncoderRepository<*>,
        desktop: MessageEncoderRepository<*>,
    ) {
        val unbound = desktop.messageClasses - android.messageClasses - DESKTOP_ONLY
        check(unbound.isEmpty()) {
            "The Android client is sent messages no encoder is bound for: ${unbound.map { it.simpleName }.sorted()}"
        }
    }
}

public object AndroidGameMessageDecoderRepository {
    private val IDENTIFIED =
        setOf(
            AndroidGameClientProt.MOVE_GAMECLICK,
            AndroidGameClientProt.CLIENT_CHEAT,
            AndroidGameClientProt.MESSAGE_PUBLIC,
            AndroidGameClientProt.MESSAGE_PRIVATE,
            AndroidGameClientProt.IF_BUTTONX,
            AndroidGameClientProt.RESUME_PAUSEBUTTON,
        ) + (ANDROID_OPLOC + ANDROID_OPLOC_V3 + ANDROID_OPOBJ + ANDROID_OPNPC).map { it.first } +
            setOf(
                AndroidGameClientProt.OPLOCT_V2,
                AndroidGameClientProt.OPLOCT_V3,
                AndroidGameClientProt.OPOBJT_V2,
                AndroidGameClientProt.OPNPCT_V2,
            ) +
            (androidDesktopLayoutDecoders() + androidCustomDecoders()).map { it.decoder.prot as AndroidGameClientProt }

    @ExperimentalStdlibApi
    public fun build(huffmanCodecProvider: HuffmanCodecProvider): MessageDecoderRepository<AndroidGameClientProt> =
        MessageDecoderRepositoryBuilder(ProtRepository.of<AndroidGameClientProt>()).apply {
            bind(AndroidMoveGameClickDecoder())
            bind(androidClientCheatDecoder())
            bind(androidMessagePublicDecoder(huffmanCodecProvider))
            bind(androidMessagePrivateDecoder(huffmanCodecProvider))
            bind(androidIfButtonXDecoder())
            bind(AndroidResumePauseButtonDecoder())
            for ((prot, op, spec) in ANDROID_OPLOC) bind(AndroidOpLocDecoder(prot, op, spec))
            for ((prot, op, spec) in ANDROID_OPLOC_V3) bind(AndroidOpLocV3Decoder(prot, op, spec))
            for ((prot, op, spec) in ANDROID_OPOBJ) bind(AndroidOpObjDecoder(prot, op, spec))
            for ((prot, op, spec) in ANDROID_OPNPC) bind(AndroidOpNpcDecoder(prot, op, spec))
            bind(AndroidOpLocTV1Decoder())
            bind(AndroidOpLocTV2Decoder())
            bind(AndroidOpObjTDecoder())
            bind(AndroidOpNpcTDecoder())
            for (b in androidDesktopLayoutDecoders() + androidCustomDecoders()) bindBound(b)
            for (prot in AndroidGameClientProt.entries) {
                if (prot in IDENTIFIED) continue
                bind(AndroidUnknownPacket::class.java, AndroidUnknownPacketDecoder(prot))
            }
        }.build()
}

/**
 * A client packet whose meaning has not been identified yet; framing is still exact because the
 * size comes from the client's own table. Servers can log these to map the remaining prots.
 */
public class AndroidUnknownPacket(
    public val opcode: Int,
    public val payload: ByteArray,
) : IncomingGameMessage {
    override val category: ClientProtCategory
        get() = GameClientProtCategory.CLIENT_EVENT

    override fun toString(): String =
        "AndroidUnknownPacket(opcode=$opcode, size=${payload.size}, payload=" +
            payload.joinToString("") { "%02x".format(it) } + ")"
}

public class AndroidUnknownPacketDecoder(
    override val prot: ClientProt,
) : MessageDecoder<AndroidUnknownPacket> {
    override fun decode(buffer: JagByteBuf): AndroidUnknownPacket {
        val payload = ByteArray(buffer.readableBytes())
        buffer.buffer.readBytes(payload)
        return AndroidUnknownPacket(prot.opcode, payload)
    }
}

/**
 * The CRC section of the Android login block. Its order has not been reverse engineered; desktop
 * order is assumed (the login succeeds either way, only CRC validation is affected).
 */
public object AndroidLoginCrcDecoder : LoginCrcDecoder by DesktopLoginCrcDecoder {
    override val clientType: OldSchoolClientType = OldSchoolClientType.ANDROID
}

@Suppress("UNCHECKED_CAST")
private fun MessageDecoderRepositoryBuilder<AndroidGameClientProt>.bindBound(b: BoundDecoder) {
    bind(b.messageClass as Class<IncomingMessage>, b.decoder as MessageDecoder<IncomingMessage>)
}
