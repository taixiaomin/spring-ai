/*
 * Copyright 2025-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ai.model;

public final class SpringAIModels {

	private SpringAIModels() {
		// Avoids instantiation
	}

	public static final String ANTHROPIC = "anthropic"; // Anthropic

	public static final String AZURE_OPENAI = "azure-openai"; // Microsoft

	public static final String BEDROCK_COHERE = "bedrock-cohere"; // Amazon

	public static final String BEDROCK_CONVERSE = "bedrock-converse"; // Amazon

	public static final String BEDROCK_TITAN = "bedrock-titan"; // Amazon

	public static final String HUGGINGFACE = "huggingface"; // Hugging Face

	public static final String MINIMAX = "minimax"; // 中国 MiniMax公司

	public static final String MISTRAL = "mistral"; // 法国 Mistral AI 公司

	public static final String OCI_GENAI = "oci-genai"; // Oracle

	public static final String OLLAMA = "ollama"; //  Ollama (一个本地运行大型语言模型的工具和服务平台。)

	public static final String OPENAI = "openai"; // OpenAI

	public static final String OPENAI_SDK = "openai-sdk"; // OpenAI

	public static final String POSTGRESML = "postgresml"; // PostgresML (在PostgreSQL数据库内构建、训练和部署机器学习模型的平台。)

	public static final String STABILITY_AI = "stabilityai"; // Stability AI (主要从事图像生成和多模态AI模型的研发，例如Stable Diffusion)

	public static final String TRANSFORMERS = "transformers"; // Hugging Face (基于Hugging Face Transformers库实现的模型调用)

	public static final String VERTEX_AI = "vertexai"; //  Google ( Google Cloud提供的统一机器学习平台，整合了AutoML和AI Platform)

	public static final String GOOGLE_GEN_AI = "google-genai"; // Google提供的生成式AI服务，如Gemini等模型。

	public static final String ZHIPUAI = "zhipuai";  // 智谱AI 中国公司，开发了GLM系列大语言模型。

	public static final String DEEPSEEK = "deepseek"; //  DeepSeek 深度求索（DeepSeek）是一家专注于通用人工智能技术研发的公司

	public static final String ELEVEN_LABS = "elevenlabs"; // ElevenLabs 致力于语音合成和音频相关AI技术的创新公司。

}
