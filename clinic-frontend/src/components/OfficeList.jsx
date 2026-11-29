import React, { useState, useEffect } from "react";
import axios from "axios";

export default function OfficeList() {
  const [offices, setOffices] = useState([]);
  const [searchText, setSearchText] = useState("");

  async function getOffices() {
    try {
      const response = await axios.get("http://localhost:8081/api/offices/find/all");
      setOffices(response.data);
    } catch (err) {
      console.error(err);
      alert("Failed to load offices");
    }
  }

  useEffect(() => {
    getOffices();
  }, []);

  async function deleteOffice(number) {
    if (window.confirm(`Are you sure you want to delete office ${number}?`)) {
      try {
        const response = await axios.delete(`http://localhost:8081/api/offices/delete/${number}`);
        alert(response.data);
        getOffices(); 
      } catch (err) {
        console.error(err);
        alert("Could not delete office");
      }
    }
  }

  const filteredOffices = offices.filter((office) => {
    const text = searchText.toLowerCase();
    return (
      office.name?.toLowerCase().includes(text) ||
      office.officeNumber?.toString().includes(text)
    );
  });

  return (
    <div style={{ padding: "20px" }}>
      <h3>Offices</h3>

      <div style={{ marginBottom: "15px" }}>
        <input
          type="text"
          placeholder="Search office..."
          value={searchText}
          onChange={(e) => setSearchText(e.target.value)}
        />
      </div>

      <table border="1" cellPadding="10" style={{ width: "100%", textAlign: "left" }}>
        <thead>
          <tr>
            <th>Office Name</th>
            <th>Number</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {filteredOffices.length > 0 ? (
            filteredOffices.map((office) => (
              <tr key={office.id || office.officeNumber}>
                <td>{office.name}</td>
                <td>{office.officeNumber}</td>
                <td>
                  <button style={{ marginRight: "10px" }}>Update</button>
                  <button onClick={() => deleteOffice(office.officeNumber)}>
                    Delete
                  </button>
                </td>
              </tr>
            ))
          ) : (
            <tr>
              <td colSpan="3" style={{ textAlign: "center" }}>
                No offices found.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}