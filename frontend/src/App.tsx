import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { Layout } from './components/Layout'
import { AgendamentosPage } from './pages/AgendamentosPage'
import { ComunicacoesPage } from './pages/ComunicacoesPage'
import { CurriculosPage } from './pages/CurriculosPage'
import { EnviarCurriculosPage } from './pages/EnviarCurriculosPage'
import { NotFoundPage } from './pages/NotFoundPage'
import { ResponderPage } from './pages/ResponderPage'

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<EnviarCurriculosPage />} />
          <Route path="curriculos" element={<CurriculosPage />} />
          <Route path="agendamentos" element={<AgendamentosPage />} />
          <Route path="comunicacoes" element={<ComunicacoesPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Route>
        {/* Página do candidato: fora do layout do RH */}
        <Route path="responder" element={<ResponderPage />} />
      </Routes>
    </BrowserRouter>
  )
}
