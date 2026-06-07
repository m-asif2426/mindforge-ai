package com.superior.mindforgeai;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ChatBotFragment extends BottomSheetDialogFragment {

    private static final MediaType JSON_MEDIA = MediaType.get("application/json; charset=utf-8");

    // Static cache — topic ke hisaab se conversation save rehti hai
    private static final Map<String, List<ChatBotActivity.ChatMessage>> conversationCache = new HashMap<>();

    private RecyclerView rvMessages;
    private EditText etInput;
    private ImageButton btnSend, btnClose;
    private ChatBotActivity.ChatAdapter adapter;
    private OkHttpClient client;
    private String topic;
    private List<ChatBotActivity.ChatMessage> messages;
    private boolean loading = false;

    public static ChatBotFragment newInstance(String topic) {
        ChatBotFragment f = new ChatBotFragment();
        Bundle args = new Bundle();
        args.putString("TOPIC", topic);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.MindForge_BottomSheetDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chatbot_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        topic = getArguments() != null ? getArguments().getString("TOPIC", "This topic") : "This topic";

        // BottomSheet ko expand karo — puri screen cover kare
        View parent = (View) view.getParent();
        if (parent != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(parent);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setSkipCollapsed(true);
        }

        rvMessages = view.findViewById(R.id.rvChatMessages);
        etInput = view.findViewById(R.id.etChatInput);
        btnSend = view.findViewById(R.id.btnSend);
        btnClose = view.findViewById(R.id.btnChatBack);

        TextView tvTitle = view.findViewById(R.id.tvChatTitle);
        tvTitle.setText("Chat: " + topic);

        client = new OkHttpClient();

        // Pichli conversation load karo ya nayi banao
        if (conversationCache.containsKey(topic)) {
            messages = conversationCache.get(topic);
        } else {
            messages = new ArrayList<>();
            messages.add(new ChatBotActivity.ChatMessage(
                    "👋 Ask me anything about \"" + topic + "\"!", false));
            conversationCache.put(topic, messages);
        }

        adapter = new ChatBotActivity.ChatAdapter(messages);
        rvMessages.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvMessages.setAdapter(adapter);
        rvMessages.scrollToPosition(messages.size() - 1);

        // Entrance animation
        rvMessages.setAlpha(0f);
        rvMessages.animate().alpha(1f).setDuration(400).start();

        btnClose.setOnClickListener(v -> dismiss());
        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String text = etInput.getText().toString().trim();
        if (text.isEmpty() || loading) return;

        etInput.setText("");
        messages.add(new ChatBotActivity.ChatMessage(text, true));
        adapter.notifyItemInserted(messages.size() - 1);
        rvMessages.scrollToPosition(messages.size() - 1);

        loading = true;
        callDeepSeek(text);
    }

    private void callDeepSeek(String userMessage) {
        JSONObject body = new JSONObject();
        try {
            body.put("model", "deepseek-chat");
            body.put("temperature", 0.5);
            body.put("max_tokens", 2048);
            body.put("stream", false);

            JSONArray msgs = new JSONArray();
            JSONObject sys = new JSONObject();
            sys.put("role", "system");
            sys.put("content", "You are a helpful tutor. The user is learning about: " + topic +
                    ". Answer concisely and clearly. Stay on topic. Use markdown for formatting.");
            msgs.put(sys);

            // Conversation history bhi bhejo (last 6 messages)
            int start = Math.max(1, messages.size() - 6);
            for (int i = start; i < messages.size(); i++) {
                ChatBotActivity.ChatMessage msg = messages.get(i);
                JSONObject m = new JSONObject();
                m.put("role", msg.isUser ? "user" : "assistant");
                m.put("content", msg.text);
                msgs.put(m);
            }

            body.put("messages", msgs);
        } catch (Exception e) {
            loading = false;
            return;
        }

        SharedPreferences prefs = requireActivity().getSharedPreferences("MindForgePrefs",
                android.content.Context.MODE_PRIVATE);
        String apiKey = prefs.getString("apiKey", "");
        if (apiKey.isEmpty()) apiKey = "sk-c63f425226ce4ffba7b80c3daa758105";

        Request request = new Request.Builder()
                .url("https://api.deepseek.com/chat/completions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(), JSON_MEDIA))
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() -> {
                    loading = false;
                    messages.add(new ChatBotActivity.ChatMessage("Error: " + e.getMessage(), false));
                    adapter.notifyItemInserted(messages.size() - 1);
                    rvMessages.scrollToPosition(messages.size() - 1);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String respBody = response.body() != null ? response.body().string() : "";
                try {
                    if (!response.isSuccessful()) {
                        if (getActivity() == null) return;
                        requireActivity().runOnUiThread(() -> {
                            loading = false;
                            messages.add(new ChatBotActivity.ChatMessage("API error " + response.code(), false));
                            adapter.notifyItemInserted(messages.size() - 1);
                        });
                        return;
                    }
                    JSONObject json = new JSONObject(respBody);
                    String reply = json.getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");

                    if (getActivity() == null) return;
                    requireActivity().runOnUiThread(() -> {
                        loading = false;
                        messages.add(new ChatBotActivity.ChatMessage(reply, false));
                        adapter.notifyItemInserted(messages.size() - 1);
                        rvMessages.scrollToPosition(messages.size() - 1);
                    });
                } catch (Exception e) {
                    if (getActivity() == null) return;
                    requireActivity().runOnUiThread(() -> {
                        loading = false;
                        messages.add(new ChatBotActivity.ChatMessage("Parse error", false));
                        adapter.notifyItemInserted(messages.size() - 1);
                    });
                } finally {
                    response.close();
                }
            }
        });
    }

    /** Topic ke liye conversation history clear karo */
    public static void clearConversation(String topic) {
        conversationCache.remove(topic);
    }
}
