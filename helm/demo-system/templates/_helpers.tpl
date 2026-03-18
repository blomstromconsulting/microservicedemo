{{- define "demo-system.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "demo-system.fullname" -}}
{{- if .Values.fullnameOverride -}}
{{- .Values.fullnameOverride | trunc 63 | trimSuffix "-" -}}
{{- else -}}
{{- $name := include "demo-system.name" . -}}
{{- if contains $name .Release.Name -}}
{{- .Release.Name | trunc 63 | trimSuffix "-" -}}
{{- else -}}
{{- printf "%s-%s" .Release.Name $name | trunc 63 | trimSuffix "-" -}}
{{- end -}}
{{- end -}}
{{- end -}}

{{- define "demo-system.controllerServiceName" -}}
{{- printf "%s-controller" (include "demo-system.fullname" .) -}}
{{- end -}}

{{- define "demo-system.serviceAServiceName" -}}
{{- printf "%s-service-a" (include "demo-system.fullname" .) -}}
{{- end -}}

{{- define "demo-system.serviceBServiceName" -}}
{{- printf "%s-service-b" (include "demo-system.fullname" .) -}}
{{- end -}}

{{- define "demo-system.postgresServiceName" -}}
{{- printf "%s-postgres" (include "demo-system.fullname" .) -}}
{{- end -}}
