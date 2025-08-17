package sn.ucad.sn.agenticai.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import sn.ucad.sn.agenticai.dto.ActorFilms;

import java.util.List;

@RestController
public class AIAgentController {

    private final ChatClient chatClient;

    ClassPathResource  imageResource = new ClassPathResource("/multimodal.test.jpg");

    /*@Value("classpath:/pdfs/cv.pdf")
    private Resource pdfResource;*/


    public AIAgentController(ChatClient.Builder chatClient, ChatMemory chatMemory) {
        this.chatClient = chatClient.
                defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    /**
     *
     * ZERO SHOT PROMPT
     * Endpoint to ask the LLM a question.
     * @param query The question to ask.
     * @return The response from the LLM.
     */

    @GetMapping("/chat")
    private  String askLLM(String query) {
        return chatClient
                .prompt(query)
                .system("Réponds toujours en Majuscules")
                .call()
                .content();
    }



    @GetMapping("/ask")
    private  String askAI(String query) {

      /*  List<Message> messages = List.of(
                "Bonjour, comment ça va ?",
                "Quel temps fait-il aujourd'hui ?",
                "Peux-tu me donner la recette du gâteau au chocolat ?"
        );*/
        return chatClient
                .prompt(query)
                .system("Réponds toujours en Majuscules")
                .call()
                .content();
    }


    @GetMapping("/structered-response")
    private  ActorFilms askAIStructuredResponse(String query) {

        return chatClient
                .prompt(query)
                .system("Réponds toujours en Majuscules")
                .call()
                .entity(ActorFilms.class);
    }

    @GetMapping("/structered-response-list")
    private  List<ActorFilms> askAIStructuredResponseList(String query) {

        return chatClient
                .prompt(query)
                .system("Réponds toujours en Majuscules")
                .call()
                .entity(new ParameterizedTypeReference<List<ActorFilms>>(){});
    }

    @GetMapping("/stream-response")
    private Flux<String> askAIStructuredResponseStream(String query) {

        return chatClient
                .prompt(query)
                .system("Réponds toujours en Majuscules")
                .stream()
                .content();

    }

    @GetMapping(value = "/multimoal-rag" ,produces = MediaType.TEXT_PLAIN_VALUE)
    private String askAIMultimodalRAG(String query) {

        return chatClient
                .prompt("Explique moi ce que tu vois sur cette image")
                .user(u -> u.text("Explain what do you see on this picture?")
                        .media(MimeTypeUtils.IMAGE_JPEG, this.imageResource))
                .system("Réponds toujours en Majuscules")
                .call()
                .content();


    }
}
