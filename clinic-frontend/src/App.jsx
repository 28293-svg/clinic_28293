import { useState } from 'react'
import heroImg from './assets/hero.png'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'
import './App.css'
import OfficeList from './components/OfficeList'

export default function App() {
  return (
    <div className="App">
      <h1>Kigali Clinic</h1>
      <OfficeList />
    </div>
  )
}