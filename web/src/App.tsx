import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { CandidatePage } from './pages/CandidatePage';
import { OpeningPage } from './pages/OpeningPage';
import { OpeningsPage } from './pages/OpeningsPage';
import { SchedulePage } from './pages/SchedulePage';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<Navigate to="/vagas" replace />} />
          <Route path="vagas" element={<OpeningsPage />} />
          <Route path="vagas/:openingId" element={<OpeningPage />} />
          <Route
            path="vagas/:openingId/candidaturas/:candidateId"
            element={<CandidatePage />}
          />
          <Route path="agenda" element={<SchedulePage />} />
          <Route path="*" element={<p>Página não encontrada.</p>} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
