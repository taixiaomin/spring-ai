/*
 * Copyright 2023-2024 the original author or authors.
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

package org.springframework.ai.chat.prompt;

import java.util.List;

import org.springframework.ai.model.ModelOptions;
import org.springframework.lang.Nullable;

/**
 * {@link ModelOptions} representing the common options that are portable across different
 * chat models.
 */
public interface ChatOptions extends ModelOptions {

	/**
	 * Returns the model to use for the chat.
	 * @return the model to use for the chat
	 *
	 * 获取模型名称
	 */
	@Nullable
	String getModel();

	/**
	 * Returns the frequency penalty to use for the chat.
	 * @return the frequency penalty to use for the chat
	 * <p></p>
	 * 频率惩罚是控制AI生成文本时重复使用词汇的机制。
	 * 降低模型重复生成相同词汇或短语的概率。通常在 -2.0 到 2.0 之间，多数模型默认为 0（无惩罚）
	 * 例如
	 * 低频率惩罚 (0.0):
	 * "今天天气很好，很好，真的很好..."
	 * 高频率惩罚 (1.0):
	 * "今天天气很好，阳光明媚，微风轻拂..."
	 * <p></p>
	 *
	 * 正值: 惩罚频繁出现的词汇，鼓励多样性
	 * 负值: 允许更多重复，增加一致性
	 * 零值: 不施加额外惩罚
	 */
	@Nullable
	Double getFrequencyPenalty();

	/**
	 * Returns the maximum number of tokens to use for the chat.
	 * @return the maximum number of tokens to use for the chat
	 * 最大token数限制
	 */
	@Nullable
	Integer getMaxTokens();

	/**
	 * Returns the presence penalty to use for the chat.
	 * @return the presence penalty to use for the chat
	 *
	 * <p></p>
	 * 存在惩罚参数是控制AI生成文本时引入新话题和词汇的机制
	 * 调节模型在生成文本时引入新词汇和话题的倾向。通常在 -2.0 到 2.0 之间，多数模型默认为 0（无特殊倾向）
	 *
	 * 例如：
	 * 频率惩罚 (0.8):
	 * 可能输出涉及多个不同主题的内容（即鼓励引入新的话题）
	 *
	 * <p></p>
	 * 频率惩罚 (-0.5):
	 * 更倾向于围绕初始话题展开，保持话题集中
	 *
	 */
	@Nullable
	Double getPresencePenalty();

	/**
	 * Returns the stop sequences to use for the chat.
	 * @return the stop sequences to use for the chat
	 *
	 *
	 * 定义停止标记，例如遇到(Arrays.asList("\n\n", "###")时停止生成
	 */
	@Nullable
	List<String> getStopSequences();

	/**
	 * Returns the temperature to use for the chat.
	 * @return the temperature to use for the chat
	 *
	 * 值越大，创意性回复(较高随机性)
	 * 值越小，精致性回复(较低随机性)
	 *
	 */
	@Nullable
	Double getTemperature();

	/**
	 * Returns the top K to use for the chat.
	 * @return the top K to use for the chat
	 */
	@Nullable
	Integer getTopK();

	/**
	 * Returns the top P to use for the chat.
	 * @return the top P to use for the chat
	 */
	@Nullable
	Double getTopP();

	/**
	 * Returns a copy of this {@link ChatOptions}.
	 * @return a copy of this {@link ChatOptions}
	 */
	<T extends ChatOptions> T copy();

	/**
	 * Creates a new {@link Builder} to create the default {@link ChatOptions}.
	 * @return Returns a new {@link Builder}.
	 */
	static Builder builder() {
		return new DefaultChatOptionsBuilder();
	}

	/**
	 * Builder for creating {@link ChatOptions} instance.
	 */
	interface Builder {

		/**
		 * Builds with the model to use for the chat.
		 * @param model
		 * @return the builder
		 */
		Builder model(String model);

		/**
		 * Builds with the frequency penalty to use for the chat.
		 * @param frequencyPenalty
		 * @return the builder.
		 */
		Builder frequencyPenalty(Double frequencyPenalty);

		/**
		 * Builds with the maximum number of tokens to use for the chat.
		 * @param maxTokens
		 * @return the builder.
		 */
		Builder maxTokens(Integer maxTokens);

		/**
		 * Builds with the presence penalty to use for the chat.
		 * @param presencePenalty
		 * @return the builder.
		 */
		Builder presencePenalty(Double presencePenalty);

		/**
		 * Builds with the stop sequences to use for the chat.
		 * @param stopSequences
		 * @return the builder.
		 */
		Builder stopSequences(List<String> stopSequences);

		/**
		 * Builds with the temperature to use for the chat.
		 * @param temperature
		 * @return the builder.
		 */
		Builder temperature(Double temperature);

		/**
		 * Builds with the top K to use for the chat.
		 * @param topK
		 * @return the builder.
		 */
		Builder topK(Integer topK);

		/**
		 * Builds with the top P to use for the chat.
		 * @param topP
		 * @return the builder.
		 */
		Builder topP(Double topP);

		/**
		 * Build the {@link ChatOptions}.
		 * @return the Chat options.
		 */
		ChatOptions build();

	}

}
