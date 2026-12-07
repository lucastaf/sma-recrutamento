import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { api, errorMessage } from '../api/client'
import type { UploadResultado, Vaga } from '../api/types'
import { ErrorMessage } from '../components/ErrorMessage'
import { usePolling } from '../hooks/usePolling'

export function EnviarCurriculosPage() {
  const vagas = usePolling(api.listarVagas, 0)
  const [vagaId, setVagaId] = useState<number | null>(null)
  const [arquivos, setArquivos] = useState<File[]>([])
  const [enviando, setEnviando] = useState(false)
  const [resultados, setResultados] = useState<UploadResultado[] | null>(null)
  const [erro, setErro] = useState<string | null>(null)
  const inputRef = useRef<HTMLInputElement>(null)

  const lista = vagas.data ?? []
  const vagaAtual = lista.find((v) => v.id === vagaId) ?? null

  useEffect(() => {
    if (vagaId === null && lista.length > 0) setVagaId(lista[0].id)
  }, [lista, vagaId])

  async function enviar(event: FormEvent) {
    event.preventDefault()
    if (vagaId === null || arquivos.length === 0) return
    setEnviando(true)
    setErro(null)
    try {
      setResultados(await api.enviarCurriculos(vagaId, arquivos))
      setArquivos([])
      if (inputRef.current) inputRef.current.value = ''
    } catch (e) {
      setErro(errorMessage(e))
    } finally {
      setEnviando(false)
    }
  }

  async function vagaCriada(vaga: Vaga) {
    await vagas.reload()
    setVagaId(vaga.id)
  }

  return (
    <>
      <div className="page-header">
        <h1>Enviar currículos</h1>
        <p>Os currículos enviados são analisados automaticamente pelo agente de análise.</p>
      </div>

      <div className="two-columns">
        <section className="card">
          <h2>Currículos</h2>
          <ErrorMessage message={vagas.error} />
          {lista.length === 0 && !vagas.loading ? (
            <p className="muted">Cadastre uma vaga ao lado para começar.</p>
          ) : (
            <form onSubmit={(e) => void enviar(e)} className="form">
              <label>
                Vaga
                <select value={vagaId ?? ''} onChange={(e) => setVagaId(Number(e.target.value))}>
                  {lista.map((v) => (
                    <option key={v.id} value={v.id}>
                      {v.titulo}
                    </option>
                  ))}
                </select>
              </label>

              {vagaAtual && (
                <div className="requirements">
                  <span className="small muted">Requisitos usados na análise:</span>
                  <ul>
                    {vagaAtual.requisitos.map((r, i) => (
                      <li key={i}>{r}</li>
                    ))}
                  </ul>
                </div>
              )}

              <label>
                Arquivos (PDF ou TXT, até 5 MB cada)
                <input
                  ref={inputRef}
                  type="file"
                  multiple
                  accept=".pdf,.txt,application/pdf,text/plain"
                  onChange={(e) => setArquivos(Array.from(e.target.files ?? []))}
                />
              </label>
              {arquivos.length > 0 && (
                <p className="small muted">
                  {arquivos.length} arquivo(s) selecionado(s): {arquivos.map((a) => a.name).join(', ')}
                </p>
              )}
              <ErrorMessage message={erro} />
              <div>
                <button className="btn btn-primary" type="submit" disabled={enviando || arquivos.length === 0}>
                  {enviando ? 'Enviando…' : 'Enviar currículos'}
                </button>
              </div>
            </form>
          )}

          {resultados && (
            <div className="upload-results">
              <h3>Resultado do envio</h3>
              <ul>
                {resultados.map((r, i) => (
                  <li key={i} className={r.sucesso ? 'ok' : 'fail'}>
                    <strong>{r.arquivo}</strong> — {r.sucesso ? 'recebido, análise em andamento' : r.erro}
                  </li>
                ))}
              </ul>
              {resultados.some((r) => r.sucesso) && (
                <Link to="/curriculos" className="btn btn-secondary">
                  Acompanhar as análises
                </Link>
              )}
            </div>
          )}
        </section>

        <NovaVagaForm onCreated={vagaCriada} />
      </div>
    </>
  )
}

function NovaVagaForm({ onCreated }: { onCreated: (vaga: Vaga) => Promise<void> }) {
  const [titulo, setTitulo] = useState('')
  const [descricao, setDescricao] = useState('')
  const [requisitos, setRequisitos] = useState('')
  const [salvando, setSalvando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  async function salvar(event: FormEvent) {
    event.preventDefault()
    setSalvando(true)
    setErro(null)
    try {
      const vaga = await api.criarVaga({ titulo, descricao, requisitos })
      setTitulo('')
      setDescricao('')
      setRequisitos('')
      await onCreated(vaga)
    } catch (e) {
      setErro(errorMessage(e))
    } finally {
      setSalvando(false)
    }
  }

  return (
    <section className="card">
      <h2>Nova vaga</h2>
      <form onSubmit={(e) => void salvar(e)} className="form">
        <label>
          Título
          <input value={titulo} onChange={(e) => setTitulo(e.target.value)} required maxLength={200} />
        </label>
        <label>
          Descrição
          <textarea value={descricao} onChange={(e) => setDescricao(e.target.value)} rows={3} />
        </label>
        <label>
          Requisitos (um por linha)
          <textarea
            value={requisitos}
            onChange={(e) => setRequisitos(e.target.value)}
            rows={6}
            required
            placeholder={'Java\nSpring Boot\nSQL\nGit'}
          />
        </label>
        <ErrorMessage message={erro} />
        <div>
          <button className="btn btn-secondary" type="submit" disabled={salvando}>
            {salvando ? 'Salvando…' : 'Cadastrar vaga'}
          </button>
        </div>
      </form>
    </section>
  )
}
