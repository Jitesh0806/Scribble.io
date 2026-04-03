package com.scribble.patterns.structural;
public class ChatServiceFactory {
    public static ChatService createFiltered() {
        return new LinkBlockDecorator(new CapsLockDecorator(new ProfanityFilterDecorator(new BaseChatService())));
    }
}
