package com.superior.mindforgeai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

public class ExplanationFragment extends Fragment {

    // App theme ke sath match karne wale colorful accents
    private static final int[] CARD_ACCENT_COLORS = {
            0xFF6800FF, // Brand Purple
            0xFF8C33FF, // Light Purple
            0xFF5E35B1, // Deep Purple
            0xFF7C4DFF, // Vivid Violet
            0xFF9C27B0, // Material Purple
            0xFF6200EA, // Deep Violet
            0xFF651FFF, // Accent Violet
            0xFF7B1FA2, // Dark Magenta
    };

    // Card bg tints — vibrant, visible purples
    private static final int[] CARD_BG_COLORS = {
            0xFFEDE7FF, // Deep lavender
            0xFFE8D5FF, // Rich violet
            0xFFDDD0FF, // Medium purple
            0xFFE4D4FF, // Soft amethyst
            0xFFEBDCFF, // Light orchid
            0xFFD9CCFF, // Periwinkle
            0xFFE6DAFF, // Mauve
            0xFFDDD5FF, // Thistle
    };

    // Matching stroke colors (slightly darker than bg)
    private static final int[] CARD_STROKE_COLORS = {
            0xFFBB99FF,
            0xFFAA88FF,
            0xFF9977FF,
            0xFFAA88FF,
            0xFFBB99FF,
            0xFF9977FF,
            0xFFAA88FF,
            0xFF9999FF,
    };

    private View addSectionPanel;
    private TextInputEditText etInlineQuery;
    private ExtendedFloatingActionButton fabAddSection;
    private NestedScrollView scrollView;

    public static ExplanationFragment newInstance(String explanationJson) {
        ExplanationFragment fragment = new ExplanationFragment();
        Bundle args = new Bundle();
        args.putString("explanation_json", explanationJson);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explanation, container, false);
        LinearLayout containerView = view.findViewById(R.id.explanationContainer);
        addSectionPanel = view.findViewById(R.id.addSectionPanel);
        etInlineQuery = view.findViewById(R.id.etInlineQuery);
        fabAddSection = view.findViewById(R.id.fabAddSection);
        scrollView = view.findViewById(R.id.explanationScrollView);

        if (getArguments() != null) {
            String jsonData = getArguments().getString("explanation_json");
            if (jsonData != null && !jsonData.isEmpty()) {
                try {
                    JSONArray sections = new JSONArray(jsonData);
                    for (int i = 0; i < sections.length(); i++) {
                        JSONObject section = sections.optJSONObject(i);
                        if (section == null) continue;
                        addSectionCard(inflater, containerView,
                                section.optString("heading", ""),
                                section.optString("content", ""), i);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        // FAB "Add Section" — inline panel toggle
        fabAddSection.setOnClickListener(v -> toggleAddPanel(true));

        // Close panel button
        ImageButton btnClose = view.findViewById(R.id.btnClosePanelExplanation);
        if (btnClose != null) btnClose.setOnClickListener(v -> toggleAddPanel(false));

        // "Write" button — user types heading + content via dialog (single field approach)
        MaterialButton btnWrite = view.findViewById(R.id.btnWriteOwn);
        if (btnWrite != null) btnWrite.setOnClickListener(v -> {
            String topic = etInlineQuery.getText() != null
                    ? etInlineQuery.getText().toString().trim() : "";
            toggleAddPanel(false);
            // Pass the inline topic to ContentActivity's write dialog
            if (getActivity() instanceof ContentActivity) {
                ((ContentActivity) getActivity()).showInlineWriteDialog(topic);
            }
        });

        // "Generate AI" button — uses inline query field as the prompt
        MaterialButton btnGenerate = view.findViewById(R.id.btnGenerateAI);
        if (btnGenerate != null) btnGenerate.setOnClickListener(v -> {
            String prompt = etInlineQuery.getText() != null
                    ? etInlineQuery.getText().toString().trim() : "";
            if (prompt.isEmpty()) {
                etInlineQuery.setError("Please describe what to generate");
                return;
            }
            toggleAddPanel(false);
            // ContentActivity mein generate karo
            if (getActivity() instanceof ContentActivity) {
                ((ContentActivity) getActivity()).generateExplanationSection(prompt);
            }
        });

        return view;
    }

    /** Show or hide the inline Add Section panel with animation */
    private void toggleAddPanel(boolean show) {
        if (addSectionPanel == null || fabAddSection == null) return;
        if (show) {
            addSectionPanel.setVisibility(View.VISIBLE);
            addSectionPanel.setTranslationY(addSectionPanel.getHeight());
            addSectionPanel.animate().translationY(0).setDuration(280).start();
            fabAddSection.setVisibility(View.GONE);
            // Scroll to bottom so panel is visible
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
            // Focus keyboard
            etInlineQuery.post(() -> {
                etInlineQuery.requestFocus();
                InputMethodManager imm = (InputMethodManager)
                        requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(etInlineQuery, InputMethodManager.SHOW_IMPLICIT);
            });
        } else {
            addSectionPanel.animate().translationY(addSectionPanel.getHeight()).setDuration(220)
                    .withEndAction(() -> {
                        addSectionPanel.setVisibility(View.GONE);
                        etInlineQuery.setText("");
                        etInlineQuery.clearFocus();
                    }).start();
            fabAddSection.setVisibility(View.VISIBLE);
            // Hide keyboard
            InputMethodManager imm = (InputMethodManager)
                    requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(etInlineQuery.getWindowToken(), 0);
        }
    }

    private void addSectionCard(LayoutInflater inflater, LinearLayout container,
                                String heading, String content, int index) {
        boolean hasHeading = heading != null && !heading.trim().isEmpty();
        boolean hasContent = content != null && !content.trim().isEmpty();

        if (!hasHeading && !hasContent) return;

        View card = inflater.inflate(R.layout.item_section_card, container, false);
        MaterialCardView cardView = (MaterialCardView) card;
        TextView tvHeading = card.findViewById(R.id.tvSectionHeading);
        TextView tvContent = card.findViewById(R.id.tvSectionContent);
        ImageButton btnDelete = card.findViewById(R.id.btnDeleteCard);
        View accentStrip = card.findViewById(R.id.accentStrip);

        // Index ke hisaab se color pick karo
        int colorIndex = index % CARD_ACCENT_COLORS.length;
        int accentColor = CARD_ACCENT_COLORS[colorIndex];
        int bgColor = CARD_BG_COLORS[colorIndex];
        int strokeColor = CARD_STROKE_COLORS[colorIndex];

        // Card background + stroke
        cardView.setCardBackgroundColor(bgColor);
        cardView.setStrokeColor(strokeColor);
        cardView.setStrokeWidth(3);
        cardView.setCardElevation(6f);

        // Left accent strip
        if (accentStrip != null) {
            accentStrip.setBackgroundColor(accentColor);
        }

        // Heading ko accent color mein
        if (hasHeading) {
            tvHeading.setVisibility(View.VISIBLE);
            tvHeading.setText(heading.trim());
            tvHeading.setTextColor(accentColor);
        } else {
            tvHeading.setVisibility(View.GONE);
        }

        // Content text — dark for clear readability
        if (hasContent) {
            tvContent.setVisibility(View.VISIBLE);
            tvContent.setText(MarkdownRenderer.render(content.trim()));
            tvContent.setTextColor(0xFF1D1D1F);
        } else {
            tvContent.setVisibility(View.GONE);
        }

        final int deleteIndex = index;
        btnDelete.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext(), R.style.MindForge_Dialog)
                .setTitle("Delete Section")
                .setMessage("Remove \"" + (hasHeading ? heading.trim() : "this section") + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    if (getActivity() instanceof DeleteContentCallback) {
                        ((DeleteContentCallback) getActivity()).onDeleteExplanation(deleteIndex);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show());

        // Staggered entrance animation
        card.setAlpha(0);
        card.postDelayed(() -> {
            if (getContext() == null) return;
            card.setAlpha(1);
            Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_up);
            card.startAnimation(anim);
        }, index * 80L);

        container.addView(card);
    }
}
