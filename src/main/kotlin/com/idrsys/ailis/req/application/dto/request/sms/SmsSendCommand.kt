package com.idrsys.ailis.req.application.dto.request.sms

data class SmsSendCommand(
    val receiveList: List<SmsReceiver>,
    val messageInfo: SmsMessageInfo
)

data class SmsReceiver(
    val receiveNum: String,
    val param: Map<String, String>
)

data class SmsMessageInfo(
    val msgKind: String,
    val content: String,
    val callbackNum: String
)
