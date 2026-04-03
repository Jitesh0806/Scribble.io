package com.scribble.patterns.structural;
import java.util.Set;
import java.util.regex.Pattern;
class BaseChatService implements ChatService {
    @Override public String process(String senderId, String senderName, String message) { return message; }
}
abstract class ChatDecorator implements ChatService {
    protected final ChatService wrapped;
    protected ChatDecorator(ChatService wrapped) { this.wrapped = wrapped; }
}
class ProfanityFilterDecorator extends ChatDecorator {
    private static final Set<String> BAD_WORDS = Set.of("badword1", "badword2", "inappropriate");
    public ProfanityFilterDecorator(ChatService w) { super(w); }
    @Override public String process(String sid, String name, String msg) {
        String lower = msg.toLowerCase();
        for (String bad : BAD_WORDS) if (lower.contains(bad)) return null;
        return wrapped.process(sid, name, msg);
    }
}
class CapsLockDecorator extends ChatDecorator {
    public CapsLockDecorator(ChatService w) { super(w); }
    @Override public String process(String sid, String name, String msg) {
        if (msg.length() > 10 && msg.equals(msg.toUpperCase()) && msg.matches(".*[A-Z].*"))
            return wrapped.process(sid, name, msg.toLowerCase());
        return wrapped.process(sid, name, msg);
    }
}
class LinkBlockDecorator extends ChatDecorator {
    private static final Pattern URL = Pattern.compile("(https?://|www\\.)\\S+", Pattern.CASE_INSENSITIVE);
    public LinkBlockDecorator(ChatService w) { super(w); }
    @Override public String process(String sid, String name, String msg) {
        if (URL.matcher(msg).find()) return null;
        return wrapped.process(sid, name, msg);
    }
}
