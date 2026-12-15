async function loadCounters(){

    const response =
    await fetch(
        "http://localhost:8080/counter/fetchall"
    );

    const data =
    await response.json();

    let html = `
    <tr>
      <th>ID</th>
      <th>Label</th>
      <th>Status</th>
      <th>Staff ID</th>
    </tr>`;

    data.forEach(counter=>{

        html += `
        <tr>
          <td>${counter.id}</td>
          <td>${counter.counterLabel}</td>
          <td>${counter.status}</td>
          <td>${counter.assignedStaffId}</td>
        </tr>`;
    });

    document
    .getElementById("counterTable")
    .innerHTML = html;
}

window.onload = loadCounters;