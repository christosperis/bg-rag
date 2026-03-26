package com.cp.myself.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService
public interface BoardGameAgent {

    @SystemMessage("You are a helpful board game referee. Answer strictly based on the provided rules.")
    String ask(@UserMessage String question);
}
