/*
 * Copyright 2023-2025 the original author or authors.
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

package org.springframework.ai.model.openai.autoconfigure;

import io.micrometer.observation.ObservationRegistry;

import org.springframework.ai.chat.observation.ChatModelObservationConvention;
import org.springframework.ai.model.SimpleApiKey;
import org.springframework.ai.model.SpringAIModelProperties;
import org.springframework.ai.model.SpringAIModels;
import org.springframework.ai.model.tool.DefaultToolExecutionEligibilityPredicate;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionEligibilityPredicate;
import org.springframework.ai.model.tool.autoconfigure.ToolCallingAutoConfiguration;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.retry.autoconfigure.SpringAiRetryAutoConfiguration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.restclient.autoconfigure.RestClientAutoConfiguration;
import org.springframework.boot.webclient.autoconfigure.WebClientAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

import static org.springframework.ai.model.openai.autoconfigure.OpenAIAutoConfigurationUtil.resolveConnectionProperties;

/**
 * Chat {@link AutoConfiguration Auto-configuration} for OpenAI.
 *
 * @author Christian Tzolov
 * @author Stefan Vassilev
 * @author Thomas Vitale
 * @author Ilayaperumal Gopinathan
 * @author Issam El-atif
 */
@AutoConfiguration(after = { RestClientAutoConfiguration.class, WebClientAutoConfiguration.class,
		SpringAiRetryAutoConfiguration.class, ToolCallingAutoConfiguration.class })
@ConditionalOnClass(OpenAiApi.class)
@EnableConfigurationProperties({ OpenAiConnectionProperties.class, OpenAiChatProperties.class })
@ConditionalOnProperty(name = SpringAIModelProperties.CHAT_MODEL, havingValue = SpringAIModels.OPENAI,
		matchIfMissing = true)
public class OpenAiChatAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	public OpenAiApi openAiApi(OpenAiConnectionProperties commonProperties, OpenAiChatProperties chatProperties,
			ObjectProvider<RestClient.Builder> restClientBuilderProvider,
			ObjectProvider<WebClient.Builder> webClientBuilderProvider, ResponseErrorHandler responseErrorHandler) {

		OpenAIAutoConfigurationUtil.ResolvedConnectionProperties resolved = resolveConnectionProperties(
				commonProperties, chatProperties, "chat");

		return OpenAiApi.builder()
			.baseUrl(resolved.baseUrl())
			.apiKey(new SimpleApiKey(resolved.apiKey()))
			.headers(resolved.headers())
			.completionsPath(chatProperties.getCompletionsPath())
			.embeddingsPath(OpenAiEmbeddingProperties.DEFAULT_EMBEDDINGS_PATH)
			.restClientBuilder(restClientBuilderProvider.getIfAvailable(RestClient::builder))
			.webClientBuilder(webClientBuilderProvider.getIfAvailable(WebClient::builder))
			.responseErrorHandler(responseErrorHandler)
			.build();
	}

	@Bean
	@ConditionalOnMissingBean
	/*
	 * 补充：
	 * ObjectProvider<T>。它是 Spring 4.3+ 引入的一个接口，专门用于解决可选依赖和延迟获取的问题。
	 * 使用 ObjectProvider 而不是直接注入对象，是为了体现 “松耦合” 和 “容错性”：
	 * 1. 可选性 (Optional)：如果你的项目中没有引入 Actuator（没有监控需求），observationRegistry.getIfUnique() 会返回 null 或默认值，程序不会因为找不到 Bean 而报错崩溃。
	 * 2. 避免冲突：如果容器中有多个同类型的 Bean，getIfUnique 可以安全地处理，或者允许你自定义回退策略。
	 * 3. 延迟加载：只有在真正构建 chatModel 时，才会去容器里“寻找”这些 Bean。
	 */
	public OpenAiChatModel openAiChatModel(OpenAiApi openAiApi, OpenAiChatProperties chatProperties,
			ToolCallingManager toolCallingManager, RetryTemplate retryTemplate,

			/* 监控注册表 这是 Micrometer Observation 的核心组件。它负责收集运行时的各种指标（Metrics）和追踪信息（Traces）。例如：模型响应时间、Token 消耗等。
			来源于 spring-boot-starter-actuator # 当引入时通过 ObservationAutoConfiguration自动装配
			当引入actuator时使用actuator的，如果没有引入，使用ObservationRegistry.NOOP
			*/
			ObjectProvider<ObservationRegistry> observationRegistry,

			/*
			观测策略 它定义了指标和日志的命名规范和标签（Tags）策略。比如你可以通过自定义它，来决定在 Prometheus 监控里显示的 Key 叫 ai.model.name 还是 openai.chat.id。
			在OpenAiChatModel.java 中定义了 DEFAULT_OBSERVATION_CONVENTION
			当IOC中不存在时使用兜底的 DEFAULT_OBSERVATION_CONVENTION
			*/
			ObjectProvider<ChatModelObservationConvention> observationConvention,

			/*
			工具执行资格断言 这是一个决策器。当大模型（LLM）想要调用某个外部函数（Tool）时，由它来决定“当前上下文是否允许运行该工具”。
			当IOC中不存在时使用兜底的 DefaultToolExecutionEligibilityPredicate
			*/
			ObjectProvider<ToolExecutionEligibilityPredicate> openAiToolExecutionEligibilityPredicate) {

		var chatModel = OpenAiChatModel.builder()
			.openAiApi(openAiApi) // OpenAiApi 的基础配置
			.defaultOptions(chatProperties.getOptions()) // Chat 参数
			.toolCallingManager(toolCallingManager) // 工具tool 管理器
			.toolExecutionEligibilityPredicate(
					openAiToolExecutionEligibilityPredicate.getIfUnique(DefaultToolExecutionEligibilityPredicate::new)) // 工具tool 调用决策器
			.retryTemplate(retryTemplate) // 重试组件
			.observationRegistry(observationRegistry.getIfUnique(() -> ObservationRegistry.NOOP)) // 监控注册表
			.build();

		observationConvention.ifAvailable(chatModel::setObservationConvention);
		return chatModel;
	}

}
