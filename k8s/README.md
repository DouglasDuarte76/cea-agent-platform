# Manifests Kubernetes — referência

Estes manifests são uma amostra representativa (não o conjunto completo dos 4
serviços) para demonstrar familiaridade com Deployment/Service/ConfigMap,
health probes ligadas ao Actuator, e requests/limits de recursos.

Para um ambiente real, faltaria:
- Manifests equivalentes para `order-service`, `eval-service` e `frontend`
  (mesma estrutura, adaptando porta e variáveis de ambiente)
- `Secret` para credenciais (JWT_SECRET, senhas de banco) em vez de ConfigMap
- `HorizontalPodAutoscaler` baseado em CPU ou métrica customizada (fila Kafka)
- Um `Rollout` do Argo Rollouts (em vez de `Deployment` puro) para canário
  progressivo — citado na vaga como estratégia de deploy preferida para
  agentes em produção, já que uma regressão de comportamento do modelo é
  mais sutil que um erro 500 e se beneficia de rollback automático por métrica
- Ingress com TLS e rate limiting na frente do `agent-orchestrator`

Aplicar (assumindo um cluster com os demais serviços já rodando):
```bash
kubectl apply -f k8s/agent-orchestrator-deployment.yaml
```
