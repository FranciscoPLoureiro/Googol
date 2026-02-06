package googol;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.util.HtmlUtils;
import org.springframework.stereotype.Controller;

@Controller
public class MessagingController {

    // TODO: implement the onMessage method. Don't forget the annotations.
    @MessageMapping("/message")
    @SendTo("/topic/messages")
    public Message onMessage(Message message) {
        System.out.println("Message received " + message);
        try {
            Thread.sleep(1000); // simulated delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return new Message(HtmlUtils.htmlEscape(message.content()));
    }
}