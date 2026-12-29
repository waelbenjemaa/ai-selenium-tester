export type AiProvider = 'GEMINI' | 'OPENAI' | 'ANTHROPIC';

export interface AiModelOption {
  provider: AiProvider;
  modelName: string;
  label: string;
}

export const AI_MODEL_CATALOG: readonly AiModelOption[] = [
  { provider: 'GEMINI', modelName: '', label: 'Google Gemini (Modèle par défaut serveur)' },
  { provider: 'GEMINI', modelName: 'gemini-3.8-flash', label: 'Google Gemini 3.8 Flash' },
  { provider: 'GEMINI', modelName: 'gemini-3.5-flash-lite', label: 'Google Gemini 3.5 Flash-Lite' },
  { provider: 'GEMINI', modelName: 'gemini-3.1-pro-preview', label: 'Google Gemini 3.1 Pro Preview' },
  { provider: 'OPENAI', modelName: '', label: 'OpenAI GPT (Modèle par défaut serveur)' },
  { provider: 'OPENAI', modelName: 'gpt-4o-mini', label: 'OpenAI GPT-4o Mini' },
  { provider: 'OPENAI', modelName: 'gpt-4o', label: 'OpenAI GPT-4o' },
  { provider: 'ANTHROPIC', modelName: '', label: 'Anthropic Claude (Modèle par défaut serveur)' },
  { provider: 'ANTHROPIC', modelName: 'claude-sonnet-4-5', label: 'Anthropic Claude Sonnet 4.5' },
  { provider: 'ANTHROPIC', modelName: 'claude-haiku-4-5', label: 'Anthropic Claude Haiku 4.5' }
];

export interface GenerateCampaignInput {
  projectId: string;
  targetUrl: string;
  aiProvider: AiProvider;
  modelName: string;
  usePlatformFallbackKey: boolean;
  userApiKey: string | null;
  paymentTransactionId?: string | null;
}
