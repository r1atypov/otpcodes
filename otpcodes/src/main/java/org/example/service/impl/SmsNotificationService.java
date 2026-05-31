package org.example.service.impl;

import org.example.service.NotificationService;
import org.jsmpp.bean.*;
import org.jsmpp.session.BindParameter;
import org.jsmpp.session.SMPPSession;

import java.io.InputStream;
import java.util.Properties;

public class SmsNotificationService implements NotificationService {

    private final SMPPSession session;
    private final String sourceAddr;

    public SmsNotificationService() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("sms.properties")) {

            if (is == null) {
                throw new IllegalStateException("sms.properties not found in classpath");
            }

            Properties props = new Properties();
            props.load(is);

            String host = props.getProperty("sms.host");
            int port = Integer.parseInt(props.getProperty("sms.port"));
            String systemId = props.getProperty("sms.systemId");
            String password = props.getProperty("sms.password");
            this.sourceAddr = props.getProperty("sms.sourceAddr", "OTP");

            this.session = new SMPPSession();
            session.connectAndBind(
                    host,
                    port,
                    new BindParameter(
                            BindType.BIND_TRX,
                            systemId,
                            password,
                            "cp",
                            TypeOfNumber.UNKNOWN,
                            NumberingPlanIndicator.UNKNOWN,
                            null
                    )
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize SMPP session", e);
        }
    }

    @Override
    public void sendCode(String destination, String code) {
        try {
            session.submitShortMessage(
                    "CMT",
                    TypeOfNumber.ALPHANUMERIC,
                    NumberingPlanIndicator.UNKNOWN,
                    sourceAddr,
                    TypeOfNumber.INTERNATIONAL,
                    NumberingPlanIndicator.ISDN,
                    destination,
                    new ESMClass(),
                    (byte) 0,
                    (byte) 1,
                    "", // scheduleDeliveryTime
                    "", // validityPeriod
                    new RegisteredDelivery(SMSCDeliveryReceipt.DEFAULT),
                    (byte) 0,                         // replaceIfPresentFlag
                    new GeneralDataCoding(),          // dataCoding
                    (byte) 0,                         // smDefaultMsgId
                    ("Your OTP code: " + code).getBytes()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to send SMS", e);
        }
    }
}

