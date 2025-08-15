# 银行交易管理系统

基于Java 21和Spring Boot的内存交易管理系统，支持交易创建、更新、删除和查询功能。

## 技术栈

- Java 21
- SpringBoot 3.5.4
- Maven 项目管理
- JUnit 5 测试框架

## 除了jdk之外的外部库

- spring-boot-starter-parent
作用：提供 Spring Boot 项目的统一依赖管理、默认配置和插件配置

- spring-boot-starter
作用：Spring Boot 自动配置引擎，依赖注入容器，自动化配置，应用生命周期管理

- spring-boot-starter-web
作用：构建 RESTful Web 服务的核心依赖，Web控制器，嵌入式 Tomcat 服务器，Jackson JSON处理器，校验框架支持

- spring-boot-starter-validation
作用：API 请求参数校验框架，字段级校验规则 (@NotNull, @Size等)

- spring-boot-starter-test
作用：Spring 应用测试工具套件，仅测试阶段使用，JUnit 5 + Spring 集成，Mockito (模拟对象)，AssertJ (流式断言)，Spring TestContext 框架

- lombok
作用：注解驱动代码生成器，简化Java代码编写

## 功能特性

1. **交易管理**
    - 创建新交易
    - 更新现有交易
    - 删除交易
    - 分页查询
    - 查询单个交易详情


## 构建与运行

### 构建
```bash
mvn clean package
```

### 本地运行
```bash
java -jar target/transaction-1.0.0-prod.jar
```

### 构建镜像
```bash
mvn clean package
docker build -t transaction-system:latest .
```

### 运行容器
```bash
docker run -p 8080:8080 transaction-system:latest
```

### 打tag并且推送到仓库
```bash
docker tag transaction-system:latest  [镜像仓库的地址]/transaction-system:latest
docker push [镜像仓库的地址]/transaction-system:latest
```

### 部署k8s
```bash
kubectl apply -f transaction-deployment.yaml
```

## API基本说明

### 创建交易
```angular2html
POST /api/transactions
Content-Type: application/json

{
  "amount": 100.00,
  "type": "INCOME",
  "description": "Salary",
  "category": "Salary"
}
```

### 获取交易列表
```angular2html
GET /api/transactions?page=0&size=10
```

### 获取单个交易
```angular2html
GET /api/transactions/{id}
```

### 更新交易
```angular2html
PUT /api/transactions/{id}
Content-Type: application/json

{
  "amount": 150.00,
  "type": "EXPENSE",
  "description": "Shopping",
  "category": "Personal"
}
```

### 删除交易
```angular2html
DELETE /api/transactions/{id}
```

