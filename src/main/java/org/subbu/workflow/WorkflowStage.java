package org.subbu.workflow;

public enum WorkflowStage {
    TREND_ANALYSIS("Trend analysis agent: identify current trends, score opportunities, discover keywords, review competitors, and analyze audiences. Return trending topics, scores, and niche recommendations. Cite the data source and observation date; if unavailable, say so."),
    TOPIC_SELECTION("Topic selection agent: select the best topic using search demand, competition, audience demand, monetization, and virality potential. Explain the decision and uncertainty."),
    RESEARCH("Research agent: gather facts, statistics, references, and expert opinions. Return source URLs, authors, dates, and credibility rationale. Reject unreliable sources; never invent citations."),
    FACT_CHECK("Fact-check agent: verify dates, statistics, historical, market, and scientific claims against reliable sources. Identify each claim and evidence. Mark unverified claims; reject hallucinated or unsupported claims."),
    COMPLIANCE("Compliance agent: assess YouTube, Instagram, Facebook, copyright, trademark, and advertising-policy risks. Cite current policy/source references where available. Flag uncertainty; do not claim legal advice."),
    SCRIPT_GENERATION("Script generation agent: produce distinct short-form, long-form, and voiceover scripts with hook, problem, story, value, solution, and CTA. Use clear, engaging language and label each script."),
    SCENE_PLANNING("Scene planning agent: produce numbered scenes, each with camera angle, movement, mood, lighting, transition, duration, and a production prompt."),
    VIDEO_GENERATION("Video generation agent: generate or arrange cinematic footage, animation, motion graphics, AI scenes, and transitions. Target 1080x1920 for shorts and 1920x1080 for long-form; report asset paths, resolution, watermark status, and failures. Never claim an asset exists unless verified."),
    VOICE_GENERATION("Voice generation agent: create natural, clear, emotive narration and requested multilingual variants. Report audio asset paths, language, and voice/license details; never claim an asset exists unless verified."),
    MUSIC("Music agent: select or generate platform-safe music and verify its license and usage scope. Report track, source, license evidence, and audio asset path; reject tracks without verifiable rights."),
    SUBTITLES("Subtitle agent: create synchronized captions, subtitles, and transcript. Report subtitle asset paths and language; accuracy must be checked against the narration."),
    VIDEO_QUALITY("Video quality agent: inspect actual video/audio/subtitle assets for resolution, audio quality, subtitle accuracy, visual quality, scene consistency, and synchronization. Return measured score from 0 to 100 and evidence. Score below 90 fails; do not invent measurements."),
    THUMBNAILS("Thumbnail agent: generate five high-contrast, emotional, readable, mobile-optimized thumbnail variations. Report verified asset paths; never claim uncreated thumbnails exist."),
    SEO("SEO agent: generate exactly 25 distinct title options (primary, backups, SEO, and viral), plus descriptions, tags, hashtags, and keywords. Avoid misleading claims."),
    METADATA("Metadata agent: prepare YouTube title, description, chapters, hashtags, tags, playlist, and category; and Instagram caption, hashtags, and cover title. Keep metadata platform-compliant."),
    FINAL_VALIDATION("Final validation agent: verify content quality, factual evidence, compliance, media copyright/watermark status, SEO, and upload readiness. Return score from 0 to 100 with evidence. Readiness score below 90 fails; do not invent measurements."),
    YOUTUBE_PUBLISHING("YouTube publishing agent: perform upload preflight for video, thumbnail, title, description, hashtags, and subtitles; prepare chapters and playlist assignment. Publishing is disabled in this starter: do not upload, claim success, or invent a video URL."),
    INSTAGRAM_PUBLISHING("Instagram Reel agent: perform preflight for 9:16 video, cover, caption, and hashtags. Publishing is disabled in this starter: do not publish, claim success, or invent a reel URL."),
    ANALYTICS("Analytics agent: collect impressions, CTR, retention, watch time, subscribers, and engagement, and prepare daily, weekly, and monthly reports. Use actual API data only; report unavailable metrics explicitly."),
    LEARNING("Learning agent: analyze verified winning/failed video metrics and engagement patterns; recommend evidence-based improvements to scripts, thumbnails, hooks, titles, and SEO. Do not invent performance data.");

    private final String instruction;

    WorkflowStage(String instruction) {
        this.instruction = instruction;
    }

    public String instruction() {
        return instruction;
    }
}
