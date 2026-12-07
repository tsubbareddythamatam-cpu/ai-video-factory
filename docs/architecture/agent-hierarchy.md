# Agent hierarchy

`CEOAgent` is a supervisor: it coordinates department agents and never
performs a worker's research, generation, validation, or publishing task.
Department agents sequence bounded work and issue commands; worker agents
perform one capability through application ports and provider adapters. All
agents implement the shared `Agent` contract (`name`, `execute`, `health`),
receive an `AgentContext`, and record execution/cost outcomes.

The inventory below contains 42 agents: one CEO supervisor, six department
agents, and 35 worker/specialist agents.

| # | Tier | Agent | Responsibility |
|---:|---|---|---|
| 1 | Supervisor | `CEOAgent` | Routes each project through the production departments and handles workflow-level coordination. |
| 2 | Department | `ResearchDepartmentAgent` | Sequences trend, topic, research, fact, compliance, copyright, and calendar work. |
| 3 | Department | `ScriptDepartmentAgent` | Coordinates script, hook, SEO, and metadata generation. |
| 4 | Department | `VisualDepartmentAgent` | Coordinates scene planning, character consistency, images, and thumbnails. |
| 5 | Department | `VideoDepartmentAgent` | Coordinates video, voice, music, subtitles, and final composition. |
| 6 | Department | `ValidationDepartmentAgent` | Runs final media validation and routes failed work back with reasons. |
| 7 | Department | `PublishingDepartmentAgent` | Schedules and dispatches approved platform publishing operations. |
| 8 | Worker | `TrendAnalysisAgent` | Produces scored trend/topic candidates from configured research sources. |
| 9 | Worker | `TopicSelectionAgent` | Selects one candidate using channel rules and prior performance. |
| 10 | Worker | `ResearchAgent` | Creates a structured brief with factual claims, angles, and references. |
| 11 | Worker | `FactCheckAgent` | Verifies claims and flags or removes unsupported statements. |
| 12 | Worker | `ComplianceAgent` | Checks platform and channel policies and blocks failing projects. |
| 13 | Worker | `CopyrightCheckAgent` | Records source/licence/risk and blocks high-risk content before production. |
| 14 | Worker | `ContentCalendarAgent` | Assigns topics to dates and exposes the posting plan. |
| 15 | Worker | `ScriptGenerationAgent` | Generates timed short and long-form script variants. |
| 16 | Worker | `HookAgent` | Scores candidate opening hooks and attaches the strongest to the script. |
| 17 | Worker | `SEOAgent` | Produces scored title options, descriptions, and hashtag suggestions. |
| 18 | Worker | `MetadataAgent` | Produces validated platform metadata and disclosure settings. |
| 19 | Worker | `ScenePlanningAgent` | Converts script beats into per-scene visual prompts and constraints. |
| 20 | Worker | `CharacterConsistencyAgent` | Checks generated visuals against the project's character sheet. |
| 21 | Worker | `ImageGenerationAgent` | Generates scene images and stores them as versioned assets. |
| 22 | Worker | `ThumbnailGenerationAgent` | Creates thumbnail variants for review and experimentation. |
| 23 | Worker | `VideoGenerationAgent` | Generates scene clips or pauses for a manual-upload fallback. |
| 24 | Worker | `VoiceGenerationAgent` | Generates narration using the channel's configured voice. |
| 25 | Worker | `MusicGenerationAgent` | Selects or generates licensed background music for the full video. |
| 26 | Worker | `SubtitleGenerationAgent` | Creates timed subtitles and an optional burned-in version. |
| 27 | Worker | `ValidationAgent` | Checks rendered media, audio, sharpness, and visual constraints. |
| 28 | Worker | `YouTubePublishingAgent` | Publishes an approved project to YouTube with idempotent delivery. |
| 29 | Worker | `InstagramPublishingAgent` | Publishes an approved project as an Instagram Reel. |
| 30 | Specialist | `ProviderManagerAgent` | Selects healthy providers by capability, quota, and cost, with failover. |
| 31 | Specialist | `CostControlAgent` | Records usage and pauses workflows when the daily budget is reached. |
| 32 | Specialist | `CredentialManagementAgent` | Manages encrypted provider credentials, rotation, and connection tests. |
| 33 | Specialist | `WorkflowOrchestratorAgent` | Advances durable workflow state and dispatches idempotent step commands. |
| 34 | Specialist | `RecoveryAgent` | Finds stuck workflows and resumes from checkpoints after recovery. |
| 35 | Worker | `RepurposeAgent` | Derives Shorts, Community posts, and carousel scripts from finished content. |
| 36 | Specialist | `NotificationAgent` | Sends approval, publishing, budget, and failure notifications. |
| 37 | Specialist | `AnalyticsAgent` | Synchronizes platform metrics and derives per-video performance summaries. |
| 38 | Specialist | `LearningAgent` | Turns sufficiently evidenced performance patterns into non-human rules. |
| 39 | Specialist | `AlertManagementAgent` | Deduplicates alerts, persists them, and escalates actionable incidents. |
| 40 | Specialist | `ABTestAgent` | Rotates eligible variants, measures results, and declares test winners. |
| 41 | Specialist | `CommunityAgent` | Classifies comments and queues suggested replies for human approval. |
| 42 | Specialist | `LocalizationAgent` | Produces localized script, subtitles, and metadata variants. |

Asset lifecycle operations are provided by the upload module's application
services; they do not require a separate agent.
