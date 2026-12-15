async function loadServices(){

    const response =
    await fetch(
        "http://localhost:8080/service/fetchall"
    );

    const data =
    await response.json();

    let html = `
    <tr>
      <th>ID</th>
      <th>Code</th>
      <th>Name</th>
    </tr>`;

    data.forEach(service => {

        html += `
        <tr>
          <td>${service.id}</td>
          <td>${service.serviceCode}</td>
          <td>${service.serviceName}</td>
        </tr>`;
    });

    document
    .getElementById("serviceTable")
    .innerHTML = html;
}

window.onload = loadServices;