export default class Envios {
  static #table
  static #modal
  static #currentOption
  static #form
  static #tiposEstados = []
  static #mode
  static #customers
  constructor() {
    throw new Error('No requiere instancias, todos los métodos son estáticos. Use Envios.init()')
  }

  static async init(mode = '') {
    Envios.#mode = mode
    try {
      Envios.#form = await Helpers.fetchText('./resources/html/envios.html')

      //acceder a la informacion de clientes
      let response = await Helpers.fetchJSON(`${urlAPI}/cliente`)
      if (response.message != 'ok') {
        throw new Exception(response) //JS no cuenta con una clase Exception
      }

      //Crear las opciones para un select de clientes
      Envios.#customers = Helpers.toOptionList({
        items: response.data,
        value: 'id',
        text: 'nombre',
        firstOption: 'Seleccione cliente',
      })

      Envios.#tiposEstados = (await Helpers.fetchJSON(`${urlAPI}/envio/estados`)).data
      // intentar cargar los datos de los envios
      response = await Helpers.fetchJSON(`${urlAPI}/${mode}`)
      if (response.message != 'ok') {
        throw new Error(response.message)
      }

      // agregar al <main> de index.html la capa que contendrá la tabla
      document.querySelector('main').innerHTML = `
        <div class="p-2 w-full">
            <div id="table-container" class="m-2">   </div>
        </dv>`

      Envios.#table = new Tabulator('#table-container', {
        height: tableHeight, // establecer la altura para habilitar el DOM virtual y mejorar la velocidad de procesamiento
        data: response.data,
        layout: 'fitDataTable', // ajustar columnas al ancho disponible. También fitData|fitDataFill|fitDataStretch|fitDataTable|fitColumns
        columns: [
          // definir las columnas de la tabla, para tipos datetime se utiliza formatDateTime definido en index.mjs
          { formatter: editRowButton, width: 40, hozAlign: 'center', cellClick: Envios.#editRowClick },
          { formatter: deleteRowButton, width: 40, hozAlign: 'center', cellClick: Envios.#deleteRowClick },
          { title: 'Guia', field: 'nroGuia', hozAlign: 'center', width: 90 },
          { title: 'Remitente', field: 'remitente.nombre', width: 200 },
          { title: 'Destinatario', field: 'destinatario.nombre', width: 200 },
          { title: 'Contenido', field: 'contenido', width: 150 },
          {
            title: 'Valor',
            field: 'valorDeclarado',
            visible: mode !== 'sobre',
            hozAlign: 'right',
            width: 90,
            formatter: 'money',
            formatterParams: { precision: 0 }
          },
          { title: 'Peso', field: 'peso', visible: mode !== 'sobre', width: 100 },
          {
            title: 'Costo',
            field: 'costo',
            hozAlign: 'right',
            width: 90,
            formatter: 'money',
            formatterParams: { precision: 0 }
          },
          { title: "Frágil", field: 'fragil', visible: mode !== 'sobre', hozAlign: "center", formatter: "tickCross", width: 100 },
          { title: "Certificado", field: 'certificado', visible: mode == 'sobre', hozAlign: "center", formatter: "tickCross", width: 125 },
          {
            title: "Estado Actual", field: 'estados', formatter: function (cell) {
              const lista = cell.getValue(); //Obtener lista completa de la celda
              const ultimo = lista[lista.length - 1]
              const estado = Envios.#tiposEstados.find(item => item.key === ultimo.estado);
              return `${estado.value}, ${DateTime.fromISO(ultimo.fechaHora).toFormat('yyyy-MM-dd hh:mm')}`
            },
          }
        ],
        responsiveLayout: false, // activado el scroll horizontal, también: ['hide'|true|false]
        columnDefaults: {
          tooltip: true, //show tool tips on cells
        },

        // mostrar al final de la tabla un botón para agregar registros
        footerElement: `<div class='container-fluid d-flex justify-content-end p-0'>${addRowButton}</div>`,
      })
      Envios.#table.on('tableBuilt', () => document.querySelector('#add-row').addEventListener('click', Envios.#addRow))
    } catch (e) {
      Toast.show({ title: 'Envios', message: 'Falló la carga de la información', mode: 'danger', error: e })
    }

    return this
  }

  static async #addRow() {
    Envios.#currentOption = 'add'
    Envios.#modal = new Modal({
      classes: 'col-12 col-sm-10 col-md-9 col-lg-8 col-xl-7',
      title: `<h5>Ingreso de ${Envios.#mode}</h5>`,
      content: Envios.#form,
      buttons: [
        { caption: addButton, classes: 'btn btn-primary me-2', action: () => Envios.#add() },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Envios.#modal.close() },
      ],
      doSomething: Envios.#displayDataOnForm,
    })
    Envios.#modal.show()
  }

  static async #add() {
    try {
      //Verificar si los datos cumplen con las restricciones indicaddas en el formulario HTML
      if (!Helpers.okForm('#form-envios', Envios.#otherValidations)) {
        return
      }
      //obtener del formulario el objeto con los datos que se envian a la solicitud post
      const body = Envios.#getFormData()

      //enviar la solicitud de creación con los objetos del formulario 
      let response = await Helpers.fetchJSON(`${urlAPI}/${Envios.#mode}`, {
        method: 'POST',
        body,
      })
      if (response.message === 'ok') {
        Envios.#table.addRow(response.data) //agregar envio a la tabla
        Envios.#modal.remove()
        Toast.show({ message: 'Agregado exitosamente' })
      } else {
        Toast.show({ message: `No se pudo agregar el ${Envio.#mode}`, mode: 'danger', error: response })
      }
    } catch (e) {
      Toast.show({ message: 'Falló la operacion de creacion del registro', mode: 'danger', error: e })
    }
  }

  static async #edit(cell) {
    try {
      //Verificar si los datos cumplen con las restricciones indicaddas en el formulario HTML
      if (!Helpers.okForm('#form-envios', Envios.#otherValidations)) {
        return
      }
      //obtener del formulario el objeto con los datos que se envian a la solicitud PATCH
      const body = Envios.#getFormData()

      //configurar la url para enviar la solicitud PATCH
      const url = `${urlAPI}/${Envios.#mode}/${cell.getRow().getData().nroGuia}`

      //intentar enviar la solicitud de actualizacion
      let response = await Helpers.fetchJSON(url, {
        method: 'PATCH',
        body,
      })
      if (response.message === 'ok') {
        Toast.show({ message: `${Envios.#mode} actualizado exitosamente` })
        cell.getRow().update(response.data)
        Envios.#modal.remove()
      } else {
        Toast.show({ message: `No se pudo actualizar el ${Envios.#mode}`, mode: 'danger', error: response })
      }
    } catch (e) {
      Toast.show({ message: `Problemas al actualizar el ${Envios.#mode}`, mode: 'danger', error: e })
    }
  }

  static #editRowClick = async (e, cell) => {
    Envios.#currentOption = 'edit'

    Envios.#modal = new Modal({
      classes: 'col-12 col-sm-10 col-md-0 col-lg-8 col-xl-7',
      title: `<h5>Actualización de ${Envios.#mode}</h5>`,
      content: Envios.#form,
      buttons: [
        { caption: editButton, classes: 'btn btn-primary me-2', action: () => Envios.#edit(cell) },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Envios.#modal.close() },
      ],
      doSomething: idModal => Envios.#displayDataOnForm(idModal, cell.getRow().getData()),
    })
    Envios.#modal.show()
  }


  static #deleteRowClick = async (e, cell) => {
    Envios.#currentOption = 'delete'

    Envios.#modal = new Modal({
      classes: 'col-12 col-sm-10 col-md-0 col-lg-8 col-xl-7',
      title: `<h5>Eliminación de ${Envios.#mode}</h5>`,
      content: `<span class="text-back dark:text-gray-300">
                    Confirme la eliminacion del ${Envios.#mode}:<br>
                    ${cell.getRow().getData().nroGuia} - ${cell.getRow().getData().contenido}<br>
                    Remitente: ${cell.getRow().getData().remitente.nombre}<br>
                    Destinatario: ${cell.getRow().getData().destinatario.nombre}<br>
                    Dirección: ${cell.getRow().getData().destinatario.direccion}<br>
                    Ciudad: ${cell.getRow().getData().destinatario.ciudad}<br>
                    </span>`,
      buttons: [
        { caption: deleteButton, classes: 'btn btn-primary me-2', action: () => Envios.#delete(cell) },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Envios.#modal.close() },
      ],
    })
    Envios.#modal.show()
  }

  static async #delete(cell) {
    try {
      const url = `${urlAPI}/${Envios.#mode}/${cell.getRow().getData().nroGuia}`

      // enviar la solicitud de eliminacion
      let response = await Helpers.fetchJSON(url, {
        method: 'DELETE',
      })
      if (response.message === 'ok') {
        Toast.show({ message: `${Envios.#mode} eliminado exitosamente` })
        cell.getRow().delete()
        Envios.#modal.close()
      } else {
        Toast.show({ message: `No se pudo eliminar el ${Envios.#mode}`, mode: 'danger', error: response })
      }
    } catch (e) {
      Toast.show({ message: `Problemas al eliminar el ${Envios.#mode}`, mode: 'danger', error: e })
    }
  }

  static #toComplete(idModal, rowData) {
    console.warn('Sin implementar Envios.toComplete()')
  }

  static #displayDataOnForm(idModal, rowData) {
    //referenciar el select "remitente"
    const selectRemitente = document.querySelector(`#${idModal} #remitente`)

    //asignar la lista de opciones al select "cliente" de envios.html
    selectRemitente.innerHTML = Envios.#customers

    const selectDestinatario = document.querySelector(`#${idModal} #destinatario`)
    selectDestinatario.innerHTML = Envios.#customers

    if (Envios.#mode === 'sobre') {
      document.querySelector(`#${idModal} #div-certificado`).style.visibility = 'visible'
      document.querySelector(`#${idModal} #div-fragil`).style.visibility = 'hidden'
      document.querySelector(`#${idModal} #div-peso-valor`).style.display = 'none'
      document.querySelector(`#${idModal} #contenido`).value = 'Documentos'
      document.querySelector(`#${idModal} #fragil`).disabled = true
      document.querySelector(`#${idModal} #valorDeclarado`).disabled = true //REVISAR
    }
    if (Envios.#currentOption === 'edit') {
      //Mostrar los datos de la fila actual en el formulario html
      document.querySelector(`#${idModal} #nroGuia`).value = rowData.nroGuia
      document.querySelector(`#${idModal} #certificado`).checked = rowData.certificado
      document.querySelector(`#${idModal} #fragil`).checked = rowData.fragil
      document.querySelector(`#${idModal} #contenido`).value = rowData.contenido
      document.querySelector(`#${idModal} #peso`).value = rowData.peso
      document.querySelector(`#${idModal} #valorDeclarado`).value = rowData.valorDeclarado
      selectDestinatario.value = rowData.destinatario.id
      selectRemitente.value = rowData.remitente.id
    }

  }

  /**
   * Recupera los datos del formulario y crea un objeto para ser retornado
   * @returns Un objeto con los datos del usuario
   */

  static #getFormData() {
    //recuerde utilizar parseInt(), parseFloat() o Number() cuando sea necesario
    return {
      nroGuia: document.querySelector(`#${Envios.#modal.id} #nroGuia`).value,
      fragil: document.querySelector(`#${Envios.#modal.id} #fragil`).checked,
      certificado: document.querySelector(`#${Envios.#modal.id} #certificado`).checked,
      remitente: document.querySelector(`#${Envios.#modal.id} #remitente`).value,
      destinatario: document.querySelector(`#${Envios.#modal.id} #destinatario`).value,
      contenido: document.querySelector(`#${Envios.#modal.id} #contenido`).value,
      peso: parseFloat(document.querySelector(`#${Envios.#modal.id} #peso`).value),
      valorDeclarado: parseFloat(document.querySelector(`#${Envios.#modal.id} #valorDeclarado`).value),

    }
  }
  static #otherValidations() {
    //Referenciar los elementos <select> remitente y destinatario
    const remitente = document.querySelector(`#${Envios.#modal.id} #remitente`)
    const destinatario = document.querySelector(`#${Envios.#modal.id} #destinatario`)
    if (!remitente.value) {
      Toast.show({ message: 'Falta seleccionar un remitente', mode: 'warning' })
      return false
    }
    if (!destinatario.value) {
      Toast.show({ message: 'Falta seleccionar un destinatario', mode: 'warning' })
      return false
    }
    if (remitente.value === destinatario.value) {
      Toast.show({ message: 'El destinatario debe ser distinto al remitente', mode: 'warning' })
      return false
    }
    return true
  }
}