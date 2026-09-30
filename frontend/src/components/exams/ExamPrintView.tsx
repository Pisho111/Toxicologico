import type { ExamRecord } from '../../types/exam'

export function ExamPrintView({ exam }: { exam: ExamRecord | null }) {
  if (!exam) {
    return <div className="print-shell print-empty">Carregando documento...</div>
  }

  const details = exam.details ?? {}
  const isUrine = exam.examType === 'TOXICOLOGICO_URINA'
  const printDate = new Date().toLocaleDateString('pt-BR')

  return (
    <div className="print-shell">
      <div className="print-document">
        <header className="print-header">
          <div>
            <div className="print-kicker">Toxicologico</div>
            <h1>{isUrine ? 'Teste Toxicológico (Urina)' : 'Teste Etilômetro (Bafômetro)'}</h1>
          </div>
          <div className="print-date-box">{printDate}</div>
        </header>

        <section className="print-section">
          <h2>Identificação</h2>
          <div className="print-grid">
            <div><span>Nome completo</span><strong>{exam.employeeName}</strong></div>
            <div><span>DN</span><strong>{details.employeeBirthDate ?? '—'}</strong></div>
            <div><span>Empresa</span><strong>{exam.companyName}</strong></div>
            <div><span>Registro AC</span><strong>{details.employeeRegistration ?? '—'}</strong></div>
            <div><span>Contato</span><strong>{details.contact ?? '—'}</strong></div>
          </div>
        </section>

        {isUrine ? (
          <>
            <section className="print-section">
              <h2>Anuência</h2>
              <p className="print-quote">Estou ciente, concordo e autorizo ser submetido na presente data aos procedimentos e medidas descritas no Programa de Conscientização do Uso de Alcool e Drogas, de acordo com a NTA 24-0065, manifestando livremente minha vontade em realizar o procedimento para coleta de urina para análise toxicológica por meio da assinatura do presente termo.</p>
              <div className="signature-row"><span>Assinatura do colaborador ou terceiro</span><span className="signature-line" /></div>
              <div className="signature-row small"><span>Data</span><span className="signature-line short" /></div>
            </section>

            <section className="print-section">
              <h2>Examinador</h2>
              <div className="print-grid two-columns">
                <div><span>Nome</span><strong>{exam.technicianName}</strong></div>
                <div><span>COREN</span><strong>{details.technicianCoren ?? '—'}</strong></div>
              </div>
              <div className="print-grid two-columns">
                <div><span>Motivo</span><strong>{exam.reason}</strong></div>
              </div>
            </section>

            <section className="print-section">
              <h2>Coleta da urina</h2>
              <div className="print-grid">
                <div><span>Data</span><strong>{details.collectionDate ?? '—'}</strong></div>
                <div><span>Hora</span><strong>{details.collectionTime ?? '—'}</strong></div>
                <div><span>Temperatura</span><strong>{details.temperatureCelsius ?? '—'} °C</strong></div>
                <div><span>Medicamentos</span><strong>{details.medications ?? '—'}</strong></div>
              </div>
            </section>

            <section className="print-section">
              <h2>Resultado</h2>
              <div className="print-grid two-columns">
                <div><span>Teste de urina</span><strong>{details.urineResult ?? '—'}</strong></div>
                <div><span>Resultado final</span><strong>{exam.finalResult}</strong></div>
              </div>
              <p className="print-inline-field">Positivo, para: {details.positiveFor ?? '__________________'}</p>
              <p className="print-inline-field">Observação: {details.observation ?? '—'}</p>
            </section>

            <section className="print-section">
              <div className="signature-row"><span>Assinatura do examinador</span><span className="signature-line" /></div>
              <div className="signature-row small"><span>Nome do examinador</span><span className="signature-line short" /></div>
              <div className="signature-row small"><span>COREN</span><span className="signature-line short" /></div>
            </section>
          </>
        ) : (
          <>
            <section className="print-section">
              <h2>Examinador</h2>
              <div className="print-grid two-columns">
                <div><span>Nome</span><strong>{exam.technicianName}</strong></div>
                <div><span>COREN</span><strong>{details.technicianCoren ?? '—'}</strong></div>
              </div>
              <div className="print-grid two-columns">
                <div><span>Motivo</span><strong>{exam.reason}</strong></div>
              </div>
            </section>

            <section className="print-section">
              <h2>Dados do etilômetro</h2>
              <div className="print-grid">
                <div><span>Data e hora da realização</span><strong>{details.examDateTime ?? '—'}</strong></div>
                <div><span>Nº do etilômetro</span><strong>{details.deviceNumber ?? '—'}</strong></div>
                <div><span>Valor detectado (mg/L)</span><strong>{details.detectedValue ?? '—'}</strong></div>
                <div><span>Nº do teste</span><strong>{details.testNumber ?? '—'}</strong></div>
              </div>
            </section>

            <section className="print-section">
              <h2>Ocorrências</h2>
              <p className="print-quote multiline">{details.occurrences ?? '—'}</p>
            </section>

            <section className="print-section">
              <h2>Resultado</h2>
              <div className="print-grid two-columns">
                <div><span>Resultado final</span><strong>{exam.finalResult}</strong></div>
              </div>
              <div className="signature-row"><span>Assinatura</span><span className="signature-line" /></div>
            </section>
          </>
        )}

        <footer className="print-footer">Data de emissão: {printDate}</footer>
      </div>
    </div>
  )
}
