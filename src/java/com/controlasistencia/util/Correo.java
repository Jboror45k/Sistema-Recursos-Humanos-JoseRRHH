package com.controlasistencia.util;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;

public class Correo {

    private static final String REMITENTE =
            System.getenv("SMTP_USER");

    private static final String CLAVE =
            System.getenv("SMTP_PASSWORD");

    public static void enviar(String destino, String asunto, String html) {

        if (destino == null || destino.trim().isEmpty()) {
            System.out.println("Correo vacío");
            return;
        }

        if (REMITENTE == null || REMITENTE.trim().isEmpty()
                || CLAVE == null || CLAVE.trim().isEmpty()) {
            System.out.println("Credenciales SMTP no configuradas");
            return;
        }

        try {

            Properties props = new Properties();

            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.checkserveridentity", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");

            props.put("mail.smtp.connectiontimeout", "10000");
            props.put("mail.smtp.timeout", "10000");
            props.put("mail.smtp.writetimeout", "10000");

            Session session = Session.getInstance(
                props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication
                            getPasswordAuthentication() {
                        return new PasswordAuthentication(
                            REMITENTE, CLAVE
                        );
                    }
                }
            );

            session.setDebug(false);

            Message mensaje = new MimeMessage(session);

            mensaje.setFrom(
                new InternetAddress(REMITENTE, "Sistema RRHH")
            );

            mensaje.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(destino.trim())
            );

            mensaje.setSubject(
                MimeUtility.encodeText(asunto, "UTF-8", "B")
            );

            String contenidoFinal =
                    "<html>"
                    + "<body style='margin:0;font-family:Arial;background:#f4f6f8;'>"
                    + "<div style='max-width:600px;margin:auto;background:white;border-radius:12px;overflow:hidden;'>"
                    + "<div style='background:#1c3d5a;color:white;text-align:center;padding:25px;'>"
                    + "<h2 style='margin:0;'>Sistema de Marcaje RRHH</h2>"
                    + "<p style='font-size:12px;margin-top:5px;'>Sistema de Gestión de Recursos Humanos</p>"
                    + "</div>"
                    + "<div style='padding:20px;color:#333;'>"
                    + html
                    + "</div>"
                    + "<div style='background:#ecf0f1;text-align:center;padding:12px;font-size:12px;color:#555;'>"
                    + "© 2026 RRHH | Notificación automática del sistema"
                    + "</div>"
                    + "</div>"
                    + "</body>"
                    + "</html>";

            mensaje.setContent(
                contenidoFinal, "text/html; charset=UTF-8"
            );

            Transport.send(mensaje);

            System.out.println("Correo enviado correctamente");

        } catch (Exception e) {
            System.out.println("Error al enviar correo: "
                    + e.getClass().getSimpleName());
        }
    }
}